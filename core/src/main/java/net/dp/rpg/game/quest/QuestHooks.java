package net.dp.rpg.game.quest;

import net.dp.rpg.engine.quest.Quest;
import net.dp.rpg.engine.quest.QuestGoal;

public interface QuestHooks {
  void reward(Quest quest);

  void respawnChallenge(Quest quest, QuestGoal goal);
}
