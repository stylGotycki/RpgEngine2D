package net.dp.rpg.demo.adaptation;

import java.util.Locale;
import net.dp.rpg.engine.adaptation.FloorStatistics;
import net.dp.rpg.engine.quest.GoalType;

enum StatRow {
  ROOMS("Pokoje"),
  CRITICAL("Na ścieżce krytycznej"),
  DEAD_ENDS("Ślepe końce"),
  LOOPS("Pętle"),
  ENEMIES("Wrogowie"),
  PER_ROOM("Wrogów na pokój"),
  FIGHTING("Pokoje z wrogami"),
  MINIBOSSES("Minibossy"),
  SHOPS("Sklepy"),
  PUZZLES("Zagadki"),
  POTIONS("Mikstury"),
  HEALING("w tym leczenia"),
  QUESTS("Questy"),
  FIGHT_QUESTS("  walki"),
  EXPLORE_QUESTS("  eksploracji"),
  THINK_QUESTS("  zagadek/rozmów");

  private final String label;

  StatRow(String label) {
    this.label = label;
  }

  String label() {
    return label;
  }

  String format(double value) {
    return this == CRITICAL || this == FIGHTING ? String.format(Locale.ROOT, "%.0f%%", value * 100)
        : String.format(Locale.ROOT, "%.2f", value);
  }

  double of(FloorStatistics s) {
    return switch (this) {
      case ROOMS -> s.rooms();
      case CRITICAL -> s.criticalShare();
      case DEAD_ENDS -> s.deadEnds();
      case LOOPS -> s.loops();
      case ENEMIES -> s.enemies();
      case PER_ROOM -> s.enemiesPerRoom();
      case FIGHTING -> s.fightingShare();
      case MINIBOSSES -> s.minibosses();
      case SHOPS -> s.shops();
      case PUZZLES -> s.puzzles();
      case POTIONS -> s.potions();
      case HEALING -> s.healing();
      case QUESTS -> s.allQuests();
      case FIGHT_QUESTS -> s.quests(GoalType.KILL, GoalType.CHALLENGE);
      case EXPLORE_QUESTS -> s.quests(GoalType.REACH);
      case THINK_QUESTS -> s.quests(GoalType.PUZZLE, GoalType.TALK);
    };
  }
}
