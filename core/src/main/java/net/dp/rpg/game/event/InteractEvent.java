package net.dp.rpg.game.event;

import net.dp.rpg.engine.event.GameEvent;

public class InteractEvent implements GameEvent {
  public float x;

  public float y;

  @Override
  public void reset() {
    x = 0;
    y = 0;
  }
}
