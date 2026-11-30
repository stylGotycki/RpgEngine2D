package net.dp.rpg.game.event;

import net.dp.rpg.engine.event.GameEvent;
import net.dp.rpg.game.level.TileRoom;

public class EnterRoomEvent implements GameEvent {
  public TileRoom room;

  @Override
  public void reset() {
    room = null;
  }
}
