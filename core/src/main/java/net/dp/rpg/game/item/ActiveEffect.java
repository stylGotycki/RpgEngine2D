package net.dp.rpg.game.item;

public final class ActiveEffect {
  final PotionEffect effect;

  final boolean big;

  float remaining;

  ActiveEffect(PotionEffect effect, boolean big, float remaining) {
    this.effect = effect;
    this.big = big;
    this.remaining = remaining;
  }

  public PotionEffect effect() {
    return effect;
  }

  public boolean big() {
    return big;
  }

  public float remaining() {
    return remaining;
  }
}
