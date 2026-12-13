package net.dp.rpg.tools.measure;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import net.dp.rpg.engine.adaptation.Adaptation;
import net.dp.rpg.engine.adaptation.AdaptationPolicy;
import net.dp.rpg.engine.adaptation.PlayStyle;
import net.dp.rpg.engine.adaptation.PlayerProfile;

public final class MapSweep {
  private static final List<String> KEYS = List.of("style", "value", "floor", "seed");

  private static final List<String> SUMMARY_HEADER = List.of("style", "value", "floor", "measure", "n", "mean", "sd",
      "ci95", "min", "max");

  private static final List<String> EFFECT_HEADER = List.of("style", "floor", "measure", "meanAtMin", "meanAtBase",
      "meanAtMax", "delta", "cohenD", "pearson");

  private static final String BASE = "BASE";

  private static final int WARMUP_FLOORS = 30;

  private final MeasureOptions options;

  private final MapPipeline pipeline;

  private final AdaptationPolicy policy = new AdaptationPolicy();

  private final CsvTable summary = new CsvTable(SUMMARY_HEADER);

  private final CsvTable effect = new CsvTable(EFFECT_HEADER);

  private CsvTable raw;

  private int failures;

  public MapSweep(MeasureOptions options, MapPipeline pipeline) {
    this.options = options;
    this.pipeline = pipeline;
  }

  public static void main(String[] args) {
    if (Gdx.files == null) {
      Gdx.files = new Lwjgl3Files();
    }

    MeasureOptions options = MeasureOptions.mapDefaults().parse(args);
    System.out.println("Map sweep: " + options.describe());

    try (MapPipeline pipeline = new MapPipeline()) {
      new MapSweep(options, pipeline).run().forEach(path -> System.out.println("Written " + path.toAbsolutePath()));
    }
  }

  public List<Path> run() {
    warmUp();

    for (int floor : options.floors()) {
      List<FloorResult> base = measure(BASE, options.base().profile(), 0, floor);
      summarize(BASE, 0, floor, base);

      for (PlayStyle style : options.styles()) {
        Map<Double, List<FloorResult>> results = new LinkedHashMap<>();

        for (double value : options.values()) {
          PlayerProfile profile = options.profile(style, value);
          List<FloorResult> floors = profile.equals(options.base().profile())
              ? reuse(style.name(), value, floor, base)
              : measure(style.name(), profile, value, floor);
          results.put(value, floors);
          summarize(style.name(), value, floor, floors);
        }

        compare(style, floor, results, base);
      }
    }

    if (raw == null) {
      throw new IllegalStateException("No floor was generated, nothing to write");
    }

    if (failures > 0) {
      System.out.println(failures + " floors failed to generate and were left out");
    }

    String suffix = options.archetype().id() + ".csv";
    return List.of(raw.write(options.out().resolve("maps-raw-" + suffix)),
        summary.write(options.out().resolve("maps-summary-" + suffix)),
        effect.write(options.out().resolve("maps-effect-" + suffix)));
  }

  private void warmUp() {
    Adaptation adaptation = policy.adapt(options.base().profile(), options.archetype(), options.floors().getFirst());
    long started = System.nanoTime();

    LongStream.rangeClosed(1, WARMUP_FLOORS)
        .forEach(offset -> pipeline.measure(options.archetype(), adaptation, options.firstSeed() - offset));
    System.out.println(String.format(Locale.ROOT, "Warm-up: %d floors in %.1f s, not recorded", WARMUP_FLOORS,
        (System.nanoTime() - started) / 1e9));
  }

  private List<FloorResult> measure(String label, PlayerProfile profile, double value, int floor) {
    Adaptation adaptation = policy.adapt(profile, options.archetype(), floor);
    List<FloorResult> floors = new ArrayList<>();
    long started = System.nanoTime();

    for (int index = 0; index < options.seeds(); index++) {
      long seed = options.firstSeed() + index;

      try {
        FloorResult result = new FloorResult(seed, pipeline.measure(options.archetype(), adaptation, seed));
        floors.add(result);
        record(label, value, floor, result);
      } catch (IllegalStateException e) {
        failures++;
        System.out.println("Seed " + seed + " failed for " + label + " " + value + ": " + e.getMessage());
      }
    }

    System.out.println(String.format(Locale.ROOT, "%-11s %+.2f floor %d: %d floors in %.1f s", label, value, floor,
        floors.size(), (System.nanoTime() - started) / 1e9));
    return floors;
  }

  private List<FloorResult> reuse(String label, double value, int floor, List<FloorResult> base) {
    base.forEach(result -> record(label, value, floor, result));
    return base;
  }

  private void record(String label, double value, int floor, FloorResult result) {
    if (raw == null) {
      raw = new CsvTable(Stream.concat(KEYS.stream(), result.values().keySet().stream()).toList());
    }

    List<Object> row = new ArrayList<>(List.of(label, value, floor, result.seed()));
    row.addAll(result.values().values());
    raw.add(row);
  }

  private void summarize(String label, double value, int floor, List<FloorResult> floors) {
    FloorResult.measures(floors).forEach(measure -> {
      Summary stats = Summary.of(FloorResult.column(floors, measure));
      summary.add(List.of(label, value, floor, measure, stats.n(), stats.mean(), stats.sd(), stats.ci95(), stats.min(),
          stats.max()));
    });
  }

  private void compare(PlayStyle style, int floor, Map<Double, List<FloorResult>> results, List<FloorResult> base) {
    List<Double> values = List.copyOf(results.keySet());
    List<FloorResult> lowest = results.get(values.getFirst());
    List<FloorResult> highest = results.get(values.getLast());
    List<Double> xs = results.entrySet().stream()
        .flatMap(entry -> entry.getValue().stream().map(ignored -> entry.getKey())).toList();

    FloorResult.measures(base).forEach(measure -> {
      Summary low = Summary.of(FloorResult.column(lowest, measure));
      Summary high = Summary.of(FloorResult.column(highest, measure));
      List<Double> ys = results.values().stream().flatMap(floors -> FloorResult.column(floors, measure).stream())
          .toList();
      double pearson = xs.size() < 2 ? Double.NaN : Summary.pearson(xs, ys);

      effect.add(List.of(style.name(), floor, measure, low.mean(), Summary.of(FloorResult.column(base, measure)).mean(),
          high.mean(), high.mean() - low.mean(), Summary.cohenD(low, high), pearson));
    });
  }
}
