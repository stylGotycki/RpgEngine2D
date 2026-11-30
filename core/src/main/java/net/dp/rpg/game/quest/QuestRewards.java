package net.dp.rpg.game.quest;

import java.util.Random;

public final class QuestRewards {
  private static final double[] WEIGHTS = {0.45, 0.25, 0.20, 0.10};

  private QuestRewards() {
  }

  public static QuestRewardKind roll(Random random) {
    double roll = random.nextDouble();

    for (QuestRewardKind kind : QuestRewardKind.values()) {
      roll -= WEIGHTS[kind.ordinal()];
      if (roll < 0) {
        return kind;
      }
    }

    return QuestRewardKind.POTION;
  }
}
