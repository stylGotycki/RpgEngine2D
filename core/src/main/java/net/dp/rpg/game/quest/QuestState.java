package net.dp.rpg.game.quest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.dp.rpg.engine.quest.GoalType;
import net.dp.rpg.engine.quest.Quest;
import net.dp.rpg.engine.quest.QuestGoal;
import net.dp.rpg.game.scripts.ItemPickupScript;
import net.dp.rpg.game.scripts.NpcScript;

final class QuestState {
  final Quest quest;

  final Map<String, Integer> progress = new HashMap<>();

  final Set<String> done = new HashSet<>();

  final List<ItemPickupScript> pickups = new ArrayList<>();

  QuestStatus status = QuestStatus.OFFERED;

  NpcScript giver;

  NpcScript talker;

  boolean damaged;

  boolean puzzleSolved;

  int challengeLeft;

  QuestState(Quest quest) {
    this.quest = quest;
    quest.goals().stream().filter(goal -> goal.type() == GoalType.CHALLENGE).findFirst()
        .ifPresent(goal -> challengeLeft = goal.count());
  }

  boolean available(QuestGoal goal) {
    return done.containsAll(goal.requires());
  }

  String giverName() {
    return giver == null ? "zleceniodawcy" : giver.name();
  }
}
