package net.dp.rpg.tools.measure;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.dp.rpg.engine.adaptation.Adaptation;
import net.dp.rpg.engine.adaptation.AdaptationPolicy;
import net.dp.rpg.engine.adaptation.PlayStyle;
import net.dp.rpg.engine.adaptation.PlayerProfile;
import net.dp.rpg.engine.floor.FloorLayout;

public final class TimingSweep {
  private static final String WARMUP_OPTION = "--warmup=";

  private static final int DEFAULT_WARMUP_FLOORS = 150;

  private static final List<String> RAW_HEADER = List.of("case", "value", "floor", "seed", "rooms", "attempt",
      "layoutMs", "interiorsMs", "interiorRoomMeanMs", "interiorRoomMaxMs", "questsMs", "contentMs", "totalMs");

  private static final List<String> SUMMARY_HEADER = List.of("case", "value", "floor", "n", "roomsMean", "attemptMean",
      "totalMean", "totalSd", "totalCi95", "totalMedian", "totalP95", "totalP99", "totalMax", "layoutMean",
      "interiorsMean", "questsMean", "contentMean", "interiorRoomMean", "interiorRoomMax");

  private static final List<String> STARTUP_HEADER = List.of("measure", "millis");

  private static final String BASE = "BASE";

  private final MeasureOptions options;

  private final int warmupFloors;

  private final MapPipeline pipeline;

  private final AdaptationPolicy policy = new AdaptationPolicy();

  private final CsvTable raw = new CsvTable(RAW_HEADER);

  private final CsvTable summary = new CsvTable(SUMMARY_HEADER);

  private final CsvTable startup = new CsvTable(STARTUP_HEADER);

  public TimingSweep(MeasureOptions options, int warmupFloors, MapPipeline pipeline) {
    this.options = options;
    this.warmupFloors = warmupFloors;
    this.pipeline = pipeline;
  }

  public static MeasureOptions defaults() {
    MeasureOptions maps = MeasureOptions.mapDefaults();

    return new MeasureOptions(maps.archetype(), List.of(1, 2, 3, 4), maps.styles(), -1, 1, 1, 200, maps.firstSeed(),
        maps.base(), maps.out());
  }

  public static void main(String[] args) {
    if (Gdx.files == null) {
      Gdx.files = new Lwjgl3Files();
    }

    int warmup = DEFAULT_WARMUP_FLOORS;
    List<String> rest = new ArrayList<>();

    for (String arg : args) {
      if (arg.startsWith(WARMUP_OPTION)) {
        warmup = Integer.parseInt(arg.substring(WARMUP_OPTION.length()).trim());
      } else {
        rest.add(arg);
      }
    }

    MeasureOptions options = defaults().parse(rest.toArray(String[]::new));
    System.out.println("Timing sweep: " + options.describe() + ", " + warmup + " warm-up floors");

    long started = System.nanoTime();

    try (MapPipeline pipeline = new MapPipeline()) {
      new TimingSweep(options, warmup, pipeline).run()
          .forEach(path -> System.out.println("Written " + path.toAbsolutePath()));
    }

    System.out.println(String.format(Locale.ROOT, "Done in %.1f s", (System.nanoTime() - started) / 1e9));
  }

  public List<Path> run() {
    measureStartup();
    warmUp();

    for (int floor : options.floors()) {
      measure(BASE, options.base().profile(), 0, floor);

      for (PlayStyle style : options.styles()) {
        for (double value : options.values()) {
          PlayerProfile profile = options.profile(style, value);

          if (!profile.equals(options.base().profile())) {
            measure(style.name(), profile, value, floor);
          }
        }
      }
    }

    String suffix = options.archetype().id() + ".csv";
    return List.of(raw.write(options.out().resolve("timing-raw-" + suffix)),
        summary.write(options.out().resolve("timing-summary-" + suffix)),
        startup.write(options.out().resolve("timing-startup-" + suffix)));
  }

  private void measureStartup() {
    Adaptation adaptation = policy.adapt(options.base().profile(), options.archetype(), options.floors().getFirst());
    long started = System.nanoTime();
    StageTimes first = pipeline.generate(options.archetype(), adaptation, options.firstSeed() - 1).times();
    double firstMillis = (System.nanoTime() - started) / 1e6;

    startup.add(List.of("tilesetLoad", pipeline.tilesetMillis()));
    startup.add(List.of("corpusLoad", pipeline.corpusMillis()));
    startup.add(List.of("firstFloorCold", firstMillis));
    startup.add(List.of("firstFloorColdLayout", first.layoutMillis()));
    startup.add(List.of("firstFloorColdInteriors", first.interiorMillis()));
    startup.add(List.of("firstFloorColdQuests", first.questMillis()));
    startup.add(List.of("firstFloorColdContent", first.contentMillis()));
    System.out.println(String.format(Locale.ROOT,
        "Start-up: tileset %.0f ms, corpus %.0f ms, first floor (cold JIT) %.0f ms", pipeline.tilesetMillis(),
        pipeline.corpusMillis(), firstMillis));
  }

  private void warmUp() {
    long started = System.nanoTime();

    for (int index = 0; index < warmupFloors; index++) {
      int floor = options.floors().get(index % options.floors().size());
      Adaptation adaptation = policy.adapt(options.base().profile(), options.archetype(), floor);
      pipeline.generate(options.archetype(), adaptation, options.firstSeed() - 2 - index);
    }

    System.out.println(String.format(Locale.ROOT, "Warm-up: %d floors in %.1f s, not recorded", warmupFloors,
        (System.nanoTime() - started) / 1e9));
  }

  private void measure(String label, PlayerProfile profile, double value, int floor) {
    Adaptation adaptation = policy.adapt(profile, options.archetype(), floor);
    List<Map<String, Double>> floors = new ArrayList<>();
    long started = System.nanoTime();

    for (int index = 0; index < options.seeds(); index++) {
      long seed = options.firstSeed() + index;

      try {
        MapPipeline.Generated generated = pipeline.generate(options.archetype(), adaptation, seed);
        floors.add(record(label, value, floor, seed, generated));
      } catch (IllegalStateException e) {
        System.out.println("Seed " + seed + " failed for " + label + " " + value + ": " + e.getMessage());
      }
    }

    summarize(label, value, floor, floors);
    System.out.println(String.format(Locale.ROOT, "%-11s %+.2f floor %d: %d floors in %.1f s, mean %.1f ms", label,
        value, floor, floors.size(), (System.nanoTime() - started) / 1e9, mean(floors, "totalMs")));
  }

  private Map<String, Double> record(String label, double value, int floor, long seed,
      MapPipeline.Generated generated) {
    StageTimes times = generated.times();
    FloorLayout layout = generated.layout();
    Map<String, Double> values = new LinkedHashMap<>();

    values.put("rooms", (double) layout.graph().rooms().size());
    values.put("attempt", (double) layout.descriptor().attempt());
    values.put("layoutMs", times.layoutMillis());
    values.put("interiorsMs", times.interiorMillis());
    values.put("interiorRoomMeanMs", times.meanRoomMillis());
    values.put("interiorRoomMaxMs", times.maxRoomMillis());
    values.put("questsMs", times.questMillis());
    values.put("contentMs", times.contentMillis());
    values.put("totalMs", times.totalMillis());

    List<Object> row = new ArrayList<>(List.of(label, value, floor, seed));
    row.addAll(values.values());
    raw.add(row);

    return values;
  }

  private void summarize(String label, double value, int floor, List<Map<String, Double>> floors) {
    List<Double> totals = column(floors, "totalMs");
    Summary total = Summary.of(totals);

    summary.add(List.of(label, value, floor, floors.size(), mean(floors, "rooms"), mean(floors, "attempt"),
        total.mean(), total.sd(), total.ci95(), Summary.percentile(totals, 0.5), Summary.percentile(totals, 0.95),
        Summary.percentile(totals, 0.99), total.max(), mean(floors, "layoutMs"), mean(floors, "interiorsMs"),
        mean(floors, "questsMs"), mean(floors, "contentMs"), mean(floors, "interiorRoomMeanMs"),
        column(floors, "interiorRoomMaxMs").stream().mapToDouble(Double::doubleValue).max().orElse(Double.NaN)));
  }

  private static List<Double> column(List<Map<String, Double>> floors, String measure) {
    return floors.stream().map(floor -> floor.get(measure)).toList();
  }

  private static double mean(List<Map<String, Double>> floors, String measure) {
    return Summary.of(column(floors, measure)).mean();
  }
}
