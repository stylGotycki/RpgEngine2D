package net.dp.rpg.tools.measure;

import java.util.List;

public record StageTimes(double layoutMillis, double interiorMillis, double questMillis, double contentMillis,
    List<Double> roomMillis) {
  public StageTimes {
    roomMillis = List.copyOf(roomMillis);
  }

  public double totalMillis() {
    return layoutMillis + interiorMillis + questMillis + contentMillis;
  }

  public double meanRoomMillis() {
    return roomMillis.stream().mapToDouble(Double::doubleValue).average().orElse(Double.NaN);
  }

  public double maxRoomMillis() {
    return roomMillis.stream().mapToDouble(Double::doubleValue).max().orElse(Double.NaN);
  }
}
