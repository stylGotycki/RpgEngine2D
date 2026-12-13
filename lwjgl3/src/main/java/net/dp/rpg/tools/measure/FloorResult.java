package net.dp.rpg.tools.measure;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record FloorResult(long seed, Map<String, Double> values) {
  public FloorResult {
    values = new LinkedHashMap<>(values);
  }

  public double get(String measure) {
    return values.get(measure);
  }

  public static List<String> measures(List<FloorResult> floors) {
    return floors.isEmpty() ? List.of() : List.copyOf(floors.getFirst().values().keySet());
  }

  public static List<Double> column(List<FloorResult> floors, String measure) {
    return floors.stream().map(floor -> floor.get(measure)).toList();
  }
}
