package net.dp.rpg.tools.measure;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;
import net.dp.rpg.engine.adaptation.PlayStyle;
import net.dp.rpg.engine.adaptation.PlayerProfile;
import net.dp.rpg.engine.adaptation.ProfilePreset;
import net.dp.rpg.engine.floor.archetype.FloorArchetype;
import net.dp.rpg.engine.floor.archetype.FloorArchetypes;

public record MeasureOptions(FloorArchetype archetype, List<Integer> floors, List<PlayStyle> styles, double from,
    double to, double step, int seeds, long firstSeed, ProfilePreset base, Path out) {
  public static final String OUT_PROPERTY = "rpg.measure.out";

  public static final String DEFAULT_OUT = "measurements";

  public MeasureOptions {
    floors = List.copyOf(floors);
    styles = List.copyOf(styles);

    if (floors.isEmpty() || floors.stream().anyMatch(floor -> floor < 1)) {
      throw new IllegalArgumentException("Floors are numbered from 1, got " + floors);
    }

    if (styles.isEmpty()) {
      throw new IllegalArgumentException("At least one play style must be measured");
    }

    if (from < PlayerProfile.MIN || to > PlayerProfile.MAX || from >= to) {
      throw new IllegalArgumentException("Sweep range must lie within -1..1 and grow, got " + from + ".." + to);
    }

    if (step <= 0 || step > to - from) {
      throw new IllegalArgumentException("Step must be within 0.." + (to - from) + ", got " + step);
    }

    if (seeds < 1) {
      throw new IllegalArgumentException("At least one seed is needed, got " + seeds);
    }
  }

  public static MeasureOptions parameterDefaults() {
    return new MeasureOptions(FloorArchetypes.CATACOMBS, List.of(1, 2, 3, 4), List.of(PlayStyle.values()), -1, 1,
        0.05, 1, 0, ProfilePreset.NEUTRAL, defaultOut());
  }

  public static MeasureOptions mapDefaults() {
    return new MeasureOptions(FloorArchetypes.CATACOMBS, List.of(1), List.of(PlayStyle.values()), -1, 1, 0.25, 100,
        70_000_000L, ProfilePreset.NEUTRAL, defaultOut());
  }

  public MeasureOptions parse(String... args) {
    MeasureOptions result = this;

    for (String arg : args) {
      if (!arg.startsWith("--") || !arg.contains("=")) {
        throw new IllegalArgumentException("Expected --name=value, got '" + arg + "'");
      }

      String name = arg.substring(2, arg.indexOf('='));
      String value = arg.substring(arg.indexOf('=') + 1).trim();
      result = result.with(name, value);
    }

    return result;
  }

  public List<Double> values() {
    int count = (int) Math.round((to - from) / step);

    return IntStream.rangeClosed(0, count).mapToObj(index -> Math.min(to, round(from + index * step))).distinct()
        .toList();
  }

  public PlayerProfile profile(PlayStyle style, double value) {
    return base.profile().with(style, value);
  }

  public String describe() {
    return String.format(Locale.ROOT,
        "archetype %s, floors %s, styles %s, values %.2f..%.2f step %.2f, %d seeds from %d, base %s, output %s",
        archetype.id(), floors, styles, from, to, step, seeds, firstSeed, base, out);
  }

  private MeasureOptions with(String name, String value) {
    return switch (name) {
      case "archetype" -> new MeasureOptions(FloorArchetypes.byId(value), floors, styles, from, to, step, seeds,
          firstSeed, base, out);
      case "floors" -> new MeasureOptions(archetype, floorList(value), styles, from, to, step, seeds, firstSeed, base,
          out);
      case "styles" -> new MeasureOptions(archetype, floors, styleList(value), from, to, step, seeds, firstSeed, base,
          out);
      case "from" -> new MeasureOptions(archetype, floors, styles, Double.parseDouble(value), to, step, seeds,
          firstSeed, base, out);
      case "to" -> new MeasureOptions(archetype, floors, styles, from, Double.parseDouble(value), step, seeds,
          firstSeed, base, out);
      case "step" -> new MeasureOptions(archetype, floors, styles, from, to, Double.parseDouble(value), seeds,
          firstSeed, base, out);
      case "seeds" -> new MeasureOptions(archetype, floors, styles, from, to, step, Integer.parseInt(value),
          firstSeed, base, out);
      case "first-seed" -> new MeasureOptions(archetype, floors, styles, from, to, step, seeds,
          Long.parseLong(value), base, out);
      case "base" -> new MeasureOptions(archetype, floors, styles, from, to, step, seeds, firstSeed,
          ProfilePreset.valueOf(value.toUpperCase(Locale.ROOT)), out);
      case "out" -> new MeasureOptions(archetype, floors, styles, from, to, step, seeds, firstSeed, base,
          Path.of(value));
      default -> throw new IllegalArgumentException("Unknown option --" + name
          + "; known: archetype, floors, styles, from, to, step, seeds, first-seed, base, out");
    };
  }

  private static List<Integer> floorList(String value) {
    if (value.contains("-")) {
      String[] range = value.split("-");
      return IntStream.rangeClosed(Integer.parseInt(range[0].trim()), Integer.parseInt(range[1].trim())).boxed()
          .toList();
    }

    return Arrays.stream(value.split(",")).map(String::trim).map(Integer::parseInt).toList();
  }

  private static List<PlayStyle> styleList(String value) {
    return Arrays.stream(value.split(",")).map(String::trim).map(style -> style.toUpperCase(Locale.ROOT))
        .map(PlayStyle::valueOf).toList();
  }

  private static Path defaultOut() {
    return Path.of(System.getProperty(OUT_PROPERTY, DEFAULT_OUT));
  }

  private static double round(double value) {
    return Math.round(value * 10_000) / 10_000.0;
  }
}
