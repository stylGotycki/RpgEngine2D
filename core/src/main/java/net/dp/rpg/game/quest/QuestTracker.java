package net.dp.rpg.game.quest;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.dp.rpg.engine.Engine;
import net.dp.rpg.engine.floor.FloorLayout;
import net.dp.rpg.engine.floor.graph.RoomNode;
import net.dp.rpg.engine.quest.GoalType;
import net.dp.rpg.engine.quest.Quest;
import net.dp.rpg.engine.quest.QuestGoal;
import net.dp.rpg.engine.systems.gameEvent.GameEvent;
import net.dp.rpg.engine.systems.gameEvent.GameEventListener;
import net.dp.rpg.game.TileRoom;
import net.dp.rpg.game.level.events.EnemyKilledEvent;
import net.dp.rpg.game.level.events.EnterRoomEvent;
import net.dp.rpg.game.level.events.GameMessageEvent;
import net.dp.rpg.game.level.events.ItemPickedEvent;
import net.dp.rpg.game.level.events.NpcActionEvent;
import net.dp.rpg.game.level.events.PlayerDamagedEvent;
import net.dp.rpg.game.level.events.PuzzleSolvedEvent;
import net.dp.rpg.game.level.events.QuestEvent;
import net.dp.rpg.game.level.events.QuestEventKind;
import net.dp.rpg.game.scripts.ItemPickupScript;
import net.dp.rpg.game.scripts.NpcScript;

public class QuestTracker implements GameEventListener {
  public static final List<Class<? extends GameEvent>> EVENTS = List.of(EnterRoomEvent.class, EnemyKilledEvent.class,
      ItemPickedEvent.class, PlayerDamagedEvent.class, NpcActionEvent.class, PuzzleSolvedEvent.class);

  private final FloorLayout layout;

  private final QuestTexts texts;

  private final QuestHooks hooks;

  private final Map<String, QuestState> states = new LinkedHashMap<>();

  private final Set<Integer> visited = new HashSet<>();

  public QuestTracker(List<Quest> quests, FloorLayout layout, QuestTexts texts, QuestHooks hooks) {
    this.layout = layout;
    this.texts = texts;
    this.hooks = hooks;
    quests.forEach(quest -> states.put(quest.id(), new QuestState(quest)));
  }

  public List<Quest> quests() {
    return states.values().stream().map(state -> state.quest).toList();
  }

  public QuestStatus status(String questId) {
    return states.get(questId).status;
  }

  public void registerGiver(String questId, NpcScript giver) {
    QuestState state = states.get(questId);

    if (state != null) {
      state.giver = giver;
      giver.setVariable("quest", texts.offer(state.quest));
      giver.setVariable("progress", "");
    }
  }

  public void registerTalker(String questId, NpcScript talker) {
    QuestState state = states.get(questId);

    if (state != null) {
      state.talker = talker;
      refreshTalker(state);
    }
  }

  public void registerPickup(ItemPickupScript pickup) {
    QuestState state = pickup.questId() == null ? null : states.get(pickup.questId());

    if (state != null) {
      state.pickups.add(pickup);
      if (state.status == QuestStatus.OFFERED) {
        pickup.lock("Najpierw porozmawiaj z: " + state.giverName());
      }
    }
  }

  @Override
  public void onEvent(GameEvent event) {
    if (event instanceof EnterRoomEvent enter) {
      onEnter(enter.room);
    } else if (event instanceof EnemyKilledEvent killed) {
      onKill(killed);
    } else if (event instanceof ItemPickedEvent picked && picked.questId != null) {
      QuestState state = states.get(picked.questId);

      if (state != null) {
        for (QuestGoal goal : state.quest.goals()) {
          if (goal.type() == GoalType.COLLECT && goal.target().equals(picked.item.id())) {
            state.progress.merge(goal.id(), 1, Integer::sum);
          }
        }
        evaluate(state);
      }
    } else if (event instanceof PlayerDamagedEvent damaged) {
      int room = indexOf(damaged.room);

      for (QuestState state : states.values()) {
        if (challengeRoom(state) == room) {
          state.damaged = true;
        }
      }
    } else if (event instanceof PuzzleSolvedEvent puzzle && puzzle.questId != null) {
      QuestState state = states.get(puzzle.questId);

      if (state != null) {
        state.puzzleSolved = true;
        evaluate(state);
      }
    } else if (event instanceof NpcActionEvent action && action.questId != null) {
      QuestState state = states.get(action.questId);

      if (state != null) {
        onNpcAction(state, action.action);
      }
    }
  }

  private void onEnter(TileRoom room) {
    int index = indexOf(room);

    if (index < 0) {
      return;
    }

    visited.add(index);
    for (QuestState state : states.values()) {
      QuestGoal challenge = challengeGoal(state);

      if (challenge != null && challenge.rooms().get(0) == index) {
        state.damaged = false;
        if (state.status == QuestStatus.ACTIVE && !state.done.contains(challenge.id()) && state.challengeLeft <= 0) {
          hooks.respawnChallenge(state.quest, challenge);
          state.challengeLeft = challenge.count();
        }
      }
      evaluate(state);
    }
  }

  private void onKill(EnemyKilledEvent killed) {
    int room = indexOf(killed.room);

    for (QuestState state : states.values()) {
      for (QuestGoal goal : state.quest.goals()) {
        if (goal.type() == GoalType.KILL && goal.rooms().contains(room) && goal.target().equals(killed.enemy.id())) {
          state.progress.merge(goal.id(), 1, Integer::sum);
        }
        if (goal.type() == GoalType.CHALLENGE && goal.rooms().get(0) == room) {
          state.challengeLeft--;
          state.progress.put(goal.id(), goal.count() - state.challengeLeft);
          if (state.challengeLeft <= 0 && !state.damaged && state.status == QuestStatus.ACTIVE
              && state.available(goal)) {
            markDone(state, goal);
          }
        }
      }
      evaluate(state);
    }
  }

  private void onNpcAction(QuestState state, String action) {
    switch (action) {
      case NpcScript.ACCEPT -> {
        if (state.status == QuestStatus.OFFERED) {
          state.status = QuestStatus.ACTIVE;
          state.pickups.forEach(ItemPickupScript::unlock);
          refreshTalker(state);
          publish(state, QuestEventKind.ACCEPTED, null);
          evaluate(state);
        }
      }
      case NpcScript.DECLINE -> publish(state, QuestEventKind.DECLINED, null);
      case NpcScript.TALK_CORRECT -> evaluate(state);
      case NpcScript.REWARD -> {
        if (state.status == QuestStatus.COMPLETED) {
          state.status = QuestStatus.REWARDED;
          hooks.reward(state.quest);
          publish(state, QuestEventKind.REWARDED, null);
        }
      }
      default -> {
      }
    }
  }

  private void evaluate(QuestState state) {
    if (state.status != QuestStatus.ACTIVE) {
      return;
    }

    for (QuestGoal goal : state.quest.goals()) {
      if (state.done.contains(goal.id()) || !state.available(goal)) {
        continue;
      }

      boolean complete = switch (goal.type()) {
        case KILL, COLLECT -> state.progress.getOrDefault(goal.id(), 0) >= goal.count();
        case REACH -> visited.containsAll(goal.rooms());
        case TALK -> state.talker != null && state.talker.isTalkDone();
        case PUZZLE -> state.puzzleSolved;
        case CHALLENGE -> false;
      };

      if (complete) {
        markDone(state, goal);
      }
    }
  }

  private void markDone(QuestState state, QuestGoal goal) {
    if (!state.done.add(goal.id())) {
      return;
    }

    publish(state, QuestEventKind.GOAL_DONE, goal.id());
    refreshTalker(state);

    if (state.done.size() == state.quest.goals().size()) {
      state.status = QuestStatus.COMPLETED;
      if (state.giver != null) {
        state.giver.complete();
      }
      publish(state, QuestEventKind.COMPLETED, null);
      message("Zadanie wykonane! Wróć do: " + state.giverName());
    } else {
      message("Cel wykonany: " + texts.goal(goal));
      evaluate(state);
    }
  }

  private void refreshTalker(QuestState state) {
    if (state.talker == null) {
      return;
    }

    QuestGoal talk = state.quest.goals().stream().filter(goal -> goal.type() == GoalType.TALK).findFirst().orElse(null);

    if (state.status == QuestStatus.OFFERED) {
      state.talker.lock("Nie znam cię. Porozmawiaj najpierw z: " + state.giverName() + ".");
    } else if (talk != null && !state.available(talk)) {
      state.talker.lock("Wróć, gdy będziesz miał coś dla mnie.");
    } else {
      state.talker.unlock();
    }
  }

  public List<String> lines() {
    List<String> lines = new ArrayList<>();

    for (QuestState state : states.values()) {
      switch (state.status) {
        case ACTIVE -> {
          List<String> goals = new ArrayList<>();

          for (QuestGoal goal : state.quest.goals()) {
            if (!state.done.contains(goal.id()) && state.available(goal)) {
              goals.add(texts.goal(goal) + texts.progress(goal, state.progress.getOrDefault(goal.id(), 0)));
            }
          }
          lines.add("[[!] " + String.join(", ", goals));
        }
        case COMPLETED ->
          lines.add("[#7FD36B][[X] " + texts.summary(state.quest) + " - wróć do: " + state.giverName() + "[]");
        case REWARDED -> lines.add("[#A8A8A8][[X] " + texts.summary(state.quest) + "[]");
        default -> {
        }
      }
    }

    return lines;
  }

  public Set<Integer> markedRooms() {
    Set<Integer> rooms = new HashSet<>();

    for (QuestState state : states.values()) {
      switch (state.status) {
        case OFFERED, COMPLETED -> rooms.add(state.quest.giverRoom());
        case ACTIVE -> {
          for (QuestGoal goal : state.quest.goals()) {
            if (!state.done.contains(goal.id()) && state.available(goal)) {
              rooms.addAll(goal.rooms());
            }
          }
        }
        default -> {
        }
      }
    }

    return rooms;
  }

  private QuestGoal challengeGoal(QuestState state) {
    return state.quest.goals().stream().filter(goal -> goal.type() == GoalType.CHALLENGE).findFirst().orElse(null);
  }

  private int challengeRoom(QuestState state) {
    QuestGoal goal = challengeGoal(state);

    return goal == null ? -1 : goal.rooms().get(0);
  }

  private int indexOf(TileRoom room) {
    if (room == null) {
      return -1;
    }

    RoomNode node = room.node();
    List<RoomNode> rooms = layout.graph().rooms();

    return node.index() < rooms.size() && rooms.get(node.index()) == node ? node.index() : -1;
  }

  private void publish(QuestState state, QuestEventKind kind, String goalId) {
    Engine.eventBus.publish(QuestEvent.class, e -> {
      e.kind = kind;
      e.questId = state.quest.id();
      e.template = state.quest.template();
      e.goalId = goalId;
    });
  }

  private void message(String text) {
    Engine.eventBus.publish(GameMessageEvent.class, e -> e.text = text);
  }
}
