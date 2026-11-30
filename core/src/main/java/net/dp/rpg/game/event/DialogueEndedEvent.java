package net.dp.rpg.game.event;

import net.dp.rpg.engine.event.GameEvent;

public class DialogueEndedEvent implements GameEvent {
  public String dialogueId;

  @Override
  public void reset() {
    dialogueId = null;
  }
}
