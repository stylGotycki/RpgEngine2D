package net.dp.rpg.engine.content;

public record EnemyRange(int min, int max) {
  public EnemyRange {
    if (min < 0 || max < min) {
      throw new IllegalArgumentException("Bad range " + min + ".." + max);
    }
  }
}
