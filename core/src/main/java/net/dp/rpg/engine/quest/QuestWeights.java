package net.dp.rpg.engine.quest;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;
import java.util.stream.Collectors;

public record QuestWeights(Map<GoalType, Double> weights) {
  public static final QuestWeights DEFAULTS = new QuestWeights(Map.of(GoalType.KILL, 1.0, GoalType.COLLECT, 0.0,
      GoalType.REACH, 0.7, GoalType.CHALLENGE, 0.8, GoalType.TALK, 0.8, GoalType.PUZZLE, 1.0));

  public QuestWeights {
    weights = Map.copyOf(new EnumMap<>(weights));
  }

  public double of(GoalType type) {
    return weights.getOrDefault(type, 0.0);
  }

  public QuestWeights with(GoalType type, double weight) {
    Map<GoalType, Double> changed = new EnumMap<>(GoalType.class);

    changed.putAll(weights);
    changed.put(type, Math.max(0, weight));

    return new QuestWeights(changed);
  }

  public static QuestWeights only(GoalType type) {
    return new QuestWeights(Arrays.stream(GoalType.values()).collect(Collectors.toMap(each -> each,
        each -> each == type ? 1.0 : 0.0, (first, second) -> first, () -> new EnumMap<>(GoalType.class))));
  }
}
