package net.dp.rpg.engine.adaptation;

public enum PlayStyle {
  COMBAT("Combat"),
  EXPLORATION("Exploration"),
  CAUTION("Caution"),
  PUZZLES("Puzzles"),
  SKILL("Skill");

  private final String label;

  PlayStyle(String label) {
    this.label = label;
  }

  public String label() {
    return label;
  }
}
