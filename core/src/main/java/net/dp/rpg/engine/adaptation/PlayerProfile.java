package net.dp.rpg.engine.adaptation;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;
import java.util.stream.Collectors;

public record PlayerProfile(Map<PlayStyle, Double> values) {
  public static final double NEUTRAL_VALUE = 0;

  public static final double MIN = -1;

  public static final double MAX = 1;

  public static final PlayerProfile NEUTRAL = uniform(NEUTRAL_VALUE);

  public PlayerProfile {
    Map<PlayStyle, Double> given = values;
    values = Arrays.stream(PlayStyle.values()).collect(
        Collectors.toUnmodifiableMap(style -> style, style -> clamp(given.getOrDefault(style, NEUTRAL_VALUE))));
  }

  public static PlayerProfile uniform(double value) {
    return new PlayerProfile(
        Arrays.stream(PlayStyle.values()).collect(Collectors.toMap(style -> style, style -> value)));
  }

  public double get(PlayStyle style) {
    return values.get(style);
  }

  public PlayerProfile with(PlayStyle style, double value) {
    Map<PlayStyle, Double> changed = new EnumMap<>(values);
    changed.put(style, value);
    return new PlayerProfile(changed);
  }

  public PlayerProfile blend(PlayerProfile measured, double weight) {
    return new PlayerProfile(Arrays.stream(PlayStyle.values())
        .collect(Collectors.toMap(style -> style, style -> get(style) * (1 - weight) + measured.get(style) * weight)));
  }

  static double clamp(double value) {
    return Double.isFinite(value) ? Math.max(MIN, Math.min(MAX, value)) : NEUTRAL_VALUE;
  }
}
