package net.dp.rpg.game.event;

import net.dp.rpg.engine.event.GameEvent;
import net.dp.rpg.game.level.TileRoom;

public class PlayerDamagedEvent implements GameEvent {
  public float amount;

  public String source;

  public TileRoom room;

  @Override
  public void reset() {
    amount = 0;
    source = null;
    room = null;
  }
}
