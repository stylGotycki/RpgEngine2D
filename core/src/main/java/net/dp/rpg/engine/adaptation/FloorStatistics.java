package net.dp.rpg.engine.adaptation;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.ToDoubleFunction;
import java.util.stream.Collectors;
import net.dp.rpg.engine.quest.GoalType;

public record FloorStatistics(int floors, double rooms, double criticalLength, double criticalShare, double deadEnds,
    double loops, double enemies, double fightingShare, double minibosses, double shops, double puzzles, double potions,
    double healing, Map<GoalType, Double> quests) {
  public FloorStatistics {
    Map<GoalType, Double> copy = new EnumMap<>(GoalType.class);
    copy.putAll(quests);
    quests = Map.copyOf(copy);
  }

  public static FloorStatistics of(List<FloorSample> samples) {
    Map<GoalType, Double> quests = Arrays.stream(GoalType.values())
        .collect(Collectors.toMap(type -> type, type -> mean(samples, sample -> sample.quests().getOrDefault(type, 0)),
            (first, second) -> first, () -> new EnumMap<>(GoalType.class)));

    return new FloorStatistics(samples.size(), mean(samples, FloorSample::rooms),
        mean(samples, FloorSample::criticalLength),
        mean(samples, sample -> (double) sample.criticalLength() / sample.rooms()),
        mean(samples, FloorSample::deadEnds), mean(samples, FloorSample::loops), mean(samples, FloorSample::enemies),
        mean(samples, sample -> (double) sample.fightingRooms() / sample.rooms()),
        mean(samples, FloorSample::minibosses), mean(samples, FloorSample::shops), mean(samples, FloorSample::puzzles),
        mean(samples, FloorSample::potions), mean(samples, FloorSample::healing), quests);
  }

  public double quests(GoalType... types) {
    return Arrays.stream(types).mapToDouble(type -> quests.getOrDefault(type, 0.0)).sum();
  }

  public double allQuests() {
    return quests(GoalType.values());
  }

  public double enemiesPerRoom() {
    return rooms == 0 ? 0 : enemies / rooms;
  }

  private static double mean(List<FloorSample> samples, ToDoubleFunction<FloorSample> value) {
    return samples.stream().mapToDouble(value).average().orElse(0);
  }
}
