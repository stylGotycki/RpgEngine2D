package net.dp.rpg.tools.measure;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.dp.rpg.engine.adaptation.AdaptationPolicy;
import net.dp.rpg.engine.adaptation.PlayStyle;
import net.dp.rpg.engine.adaptation.PlayerProfile;

public final class ParameterSweep {
  private static final List<String> KEYS = List.of("style", "value", "floor");

  private static final List<String> EFFECT_HEADER = List.of("style", "floor", "parameter", "atMin", "atBase", "atMax",
      "sweepMin", "sweepMax", "range", "trend");

  private final MeasureOptions options;

  private final AdaptationPolicy policy = new AdaptationPolicy();

  public ParameterSweep(MeasureOptions options) {
    this.options = options;
  }

  public static void main(String[] args) {
    MeasureOptions options = MeasureOptions.parameterDefaults().parse(args);

    System.out.println("Parameter sweep: " + options.describe());
    new ParameterSweep(options).run().forEach(path -> System.out.println("Written " + path.toAbsolutePath()));
  }

  public List<Path> run() {
    List<String> names = List.copyOf(parameters(PlayerProfile.NEUTRAL, 1).keySet());
    CsvTable sweep = new CsvTable(Stream.concat(KEYS.stream(), names.stream()).toList());
    CsvTable effect = new CsvTable(EFFECT_HEADER);

    for (PlayStyle style : options.styles()) {
      for (int floor : options.floors()) {
        Map<Double, Map<String, Double>> curve = new LinkedHashMap<>();

        for (double value : options.values()) {
          Map<String, Double> parameters = parameters(options.profile(style, value), floor);
          curve.put(value, parameters);

          List<Object> row = new ArrayList<>(List.of(style.name(), value, floor));
          row.addAll(parameters.values());
          sweep.add(row);
        }

        Map<String, Double> base = parameters(options.base().profile(), floor);
        names.forEach(name -> effect.add(effectRow(style, floor, name, curve, base.get(name))));
      }
    }

    String suffix = options.archetype().id() + ".csv";
    return List.of(sweep.write(options.out().resolve("parameters-" + suffix)),
        effect.write(options.out().resolve("parameters-effect-" + suffix)));
  }

  private Map<String, Double> parameters(PlayerProfile profile, int floor) {
    return GeneratorParameters.of(policy.adapt(profile, options.archetype(), floor));
  }

  private static List<Object> effectRow(PlayStyle style, int floor, String name,
      Map<Double, Map<String, Double>> curve, double base) {
    List<Double> values = curve.values().stream().map(parameters -> parameters.get(name)).toList();
    double min = values.stream().mapToDouble(Double::doubleValue).min().orElse(Double.NaN);
    double max = values.stream().mapToDouble(Double::doubleValue).max().orElse(Double.NaN);

    return List.of(style.name(), floor, name, values.getFirst(), base, values.getLast(), min, max, max - min,
        Trend.of(values).name());
  }
}
