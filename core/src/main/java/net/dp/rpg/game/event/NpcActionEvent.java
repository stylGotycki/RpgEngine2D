package net.dp.rpg.game.event;

import net.dp.rpg.engine.event.GameEvent;

public class NpcActionEvent implements GameEvent {
  public String questId;

  public String action;

  public String npcName;

  @Override
  public void reset() {
    questId = null;
    action = null;
    npcName = null;
  }
}
