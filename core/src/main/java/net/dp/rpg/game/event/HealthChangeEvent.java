package net.dp.rpg.game.event;

import net.dp.rpg.engine.event.GameEvent;

public class HealthChangeEvent implements GameEvent {
  public float currentHealth;

  @Override
  public void reset() {
    currentHealth = 0;
  }
}
