package net.dp.rpg.game.event;

import net.dp.rpg.engine.event.GameEvent;

public class GameMessageEvent implements GameEvent {
  public String text;

  @Override
  public void reset() {
    text = null;
  }
}
