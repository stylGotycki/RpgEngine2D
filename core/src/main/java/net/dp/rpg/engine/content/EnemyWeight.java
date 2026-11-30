package net.dp.rpg.engine.content;

public record EnemyWeight(String tag, double shallow, double deep) {
  public double at(double depthFraction) {
    return shallow + (deep - shallow) * depthFraction;
  }
}
