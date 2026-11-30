package net.dp.rpg.engine.quest;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.dp.rpg.engine.content.ContentKind;
import net.dp.rpg.engine.content.ContentTags;
import net.dp.rpg.engine.content.FloorContent;
import net.dp.rpg.engine.floor.FloorLayout;
import net.dp.rpg.engine.floor.graph.RoomNode;
import net.dp.rpg.engine.puzzle.PuzzleKind;

public final class QuestContent {
  private QuestContent() {
  }

  public static Map<String, Integer> enemies(List<Quest> quests, int room) {
    Map<String, Integer> needed = new LinkedHashMap<>();

    for (Quest quest : quests) {
      for (QuestGoal goal : quest.goals()) {
        if (goal.type() == GoalType.KILL || goal.type() == GoalType.CHALLENGE) {
          int share = share(goal, room);

          if (share > 0) {
            needed.merge(goal.target(), share, Math::max);
          }
        }
      }
    }

    return needed;
  }

  public static List<ItemRequest> items(List<Quest> quests, int room) {
    List<ItemRequest> items = new ArrayList<>();

    for (Quest quest : quests) {
      for (QuestGoal goal : quest.goals()) {
        if (goal.type() == GoalType.COLLECT) {
          for (int i = 0; i < share(goal, room); i++) {
            items.add(new ItemRequest(quest.id(), goal.target()));
          }
        }
      }
    }

    return items;
  }

  public static List<TalkerRequest> talkers(List<Quest> quests, int room) {
    return quests.stream()
        .flatMap(
            quest -> quest.goals().stream().filter(goal -> goal.type() == GoalType.TALK && goal.rooms().contains(room))
                .map(goal -> new TalkerRequest(quest.id(), goal.target())))
        .collect(Collectors.toCollection(ArrayList::new));
  }

  public static List<PuzzleRequest> puzzles(List<Quest> quests, int room) {
    return quests.stream()
        .flatMap(quest -> quest.goals().stream()
            .filter(goal -> goal.type() == GoalType.PUZZLE && goal.rooms().contains(room))
            .map(goal -> new PuzzleRequest(quest.id(), PuzzleKind.valueOf(goal.target()))))
        .collect(Collectors.toCollection(ArrayList::new));
  }

  private static int share(QuestGoal goal, int room) {
    int position = goal.rooms().indexOf(room);

    if (position < 0) {
      return 0;
    }

    int rooms = goal.rooms().size();

    return goal.count() / rooms + (position < goal.count() % rooms ? 1 : 0);
  }

  public static List<Quest> reconcile(List<Quest> quests, FloorLayout layout, FloorContent content) {
    List<Quest> result = new ArrayList<>();

    for (Quest quest : quests) {
      List<QuestGoal> goals = new ArrayList<>();

      for (QuestGoal goal : quest.goals()) {
        int placed = 0;

        for (int index : goal.rooms()) {
          RoomNode room = layout.graph().rooms().get(index);

          placed += content.of(room).spots().stream().mapToInt(spot -> switch (goal.type()) {
            case KILL -> spot.kind() == ContentKind.ENEMY && spot.tag().equals(goal.target()) ? 1 : 0;
            case CHALLENGE -> spot.kind() == ContentKind.ENEMY ? 1 : 0;
            case COLLECT -> spot.kind() == ContentKind.ITEM && spot.tag().equals(ContentTags.questItem(goal.target()))
                && quest.id().equals(spot.questId()) ? 1 : 0;
            default -> 0;
          }).sum();
        }

        boolean counted =
            goal.type() == GoalType.KILL || goal.type() == GoalType.CHALLENGE || goal.type() == GoalType.COLLECT;

        if (goal.type() == GoalType.PUZZLE) {
          goals.add(placedPuzzle(quest, goal, layout, content));
        } else {
          goals.add(counted ? goal.withCount(Math.max(1, placed)) : goal);
        }
      }

      result.add(quest.withGoals(goals));
    }

    return result;
  }

  private static QuestGoal placedPuzzle(Quest quest, QuestGoal goal, FloorLayout layout, FloorContent content) {
    RoomNode room = layout.graph().rooms().get(goal.rooms().get(0));

    return content.of(room).puzzles().stream().filter(puzzle -> quest.id().equals(puzzle.questId())).findFirst()
        .map(puzzle -> new QuestGoal(goal.id(), goal.type(), puzzle.kind().name(), 1, goal.rooms(), goal.requires()))
        .orElse(goal);
  }
}
