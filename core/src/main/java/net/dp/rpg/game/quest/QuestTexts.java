package net.dp.rpg.game.quest;

import net.dp.rpg.engine.quest.GoalType;
import net.dp.rpg.engine.quest.Quest;
import net.dp.rpg.engine.quest.QuestGoal;
import net.dp.rpg.game.enemy.EnemyRegistry;
import net.dp.rpg.game.item.ItemRegistry;

public class QuestTexts {
  private final EnemyRegistry enemies;

  private final ItemRegistry items;

  public QuestTexts(EnemyRegistry enemies, ItemRegistry items) {
    this.enemies = enemies;
    this.items = items;
  }

  public String goal(QuestGoal goal) {
    return switch (goal.type()) {
      case KILL -> "Kill " + enemies.get(goal.target()).countOf(goal.count());
      case COLLECT -> goal.count() == 1 ? "Find: " + items.get(goal.target()).name()
          : "Find: " + items.get(goal.target()).name() + " x" + goal.count();
      case REACH -> "Reach the farthest chamber";
      case CHALLENGE -> "Clear the chamber without taking damage";
      case TALK -> "Talk to the stranger and answer him right";
      case PUZZLE -> "Solve the puzzle of the chamber";
    };
  }

  public String progress(QuestGoal goal, int value) {
    return switch (goal.type()) {
      case KILL, COLLECT, CHALLENGE -> " " + Math.min(value, goal.count()) + "/" + goal.count();
      default -> "";
    };
  }

  public String summary(Quest quest) {
    return goal(quest.goals().get(quest.goals().size() - 1));
  }

  public String offer(Quest quest) {
    QuestGoal first = quest.goals().get(0);
    String ask = switch (GoalType.valueOf(quest.template())) {
      case KILL -> capitalized(enemies.get(first.target()).plural()) + " roam the chambers further on. " + goal(first)
          + " and I will pay you well.";
      case COLLECT -> "I lost something precious here. " + goal(first) + " and bring it to me.";
      case REACH -> "Nobody knows what lies in the farthest chamber. Will you find out for me?";
      case CHALLENGE -> "Show me what you can do: clear the next chamber without a single scratch.";
      case TALK -> "Someone strange further on keeps asking questions. Answer him, you may learn something.";
      case PUZZLE -> "Further on there is an old puzzle that nobody has solved. Will you try?";
    };

    return ask + " Will you help?";
  }

  private static String capitalized(String text) {
    return text.isEmpty() ? text : Character.toUpperCase(text.charAt(0)) + text.substring(1);
  }
}
