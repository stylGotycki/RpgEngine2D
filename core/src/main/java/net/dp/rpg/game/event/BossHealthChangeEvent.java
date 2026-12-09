package net.dp.rpg.game.event;

import net.dp.rpg.engine.event.GameEvent;

public class BossHealthChangeEvent  implements GameEvent {
  public float currentHealth;

  @Override
  public void reset() {
    currentHealth = 0;
  }
}
