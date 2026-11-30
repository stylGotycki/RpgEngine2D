package net.dp.rpg.game.entity;

public final class FixtureCategory {
  public static final short WALL = 0x0001;
  public static final short PLAYER_ATTACK = 0x0002;
  public static final short ENEMY = 0x0004;
  public static final short OBSTACLE = 0x0008;
  public static final short SENSOR = 0x0010;
  public static final short LIGHT = 0x0020;
  public static final short PLAYER = 0x0040;
  public static final short ENEMY_ATTACK = 0x0080;
  public static final short ITEM = 0x0200;
  public static final short NPC = 0x0400;

  public static boolean isCategory(short bits, short... categories) {
    int categoriesCombined = 0;
    for (short category : categories) {
      categoriesCombined |= category;
    }
    return (bits & categoriesCombined) != 0;
  }
}
