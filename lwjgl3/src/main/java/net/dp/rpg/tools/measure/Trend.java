package net.dp.rpg.tools.measure;

import java.util.List;
import java.util.stream.IntStream;

public enum Trend {
  FLAT,
  RISING,
  FALLING,
  MIXED;

  private static final double EPSILON = 1e-9;

  public static Trend of(List<Double> values) {
    List<Double> steps = IntStream.range(1, values.size()).mapToObj(i -> values.get(i) - values.get(i - 1)).toList();
    boolean up = steps.stream().anyMatch(step -> step > EPSILON);
    boolean down = steps.stream().anyMatch(step -> step < -EPSILON);

    if (up && down) {
      return MIXED;
    }

    return up ? RISING : down ? FALLING : FLAT;
  }
}
