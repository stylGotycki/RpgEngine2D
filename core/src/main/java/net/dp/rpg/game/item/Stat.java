package net.dp.rpg.game.item;

public enum Stat {
  STRENGTH("STR"),
  AGILITY("AGI"),
  WISDOM("INT"),
  DEFENSE("DEF");

  private final String shortName;

  Stat(String shortName) {
    this.shortName = shortName;
  }

  public String shortName() {
    return shortName;
  }

  public static Stat of(SkillType skill) {
    return switch (skill) {
      case STRENGTH -> STRENGTH;
      case AGILITY -> AGILITY;
      case WISDOM -> WISDOM;
    };
  }
}
