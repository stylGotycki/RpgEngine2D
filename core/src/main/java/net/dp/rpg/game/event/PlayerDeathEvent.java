package net.dp.rpg.game.event;

import net.dp.rpg.engine.event.GameEvent;

public class PlayerDeathEvent implements GameEvent {
  public int playerId;

  @Override
  public void reset() {
    playerId = -1;
  }
}
