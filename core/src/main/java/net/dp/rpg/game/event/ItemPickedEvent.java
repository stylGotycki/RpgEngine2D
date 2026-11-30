package net.dp.rpg.game.event;

import net.dp.rpg.engine.event.GameEvent;
import net.dp.rpg.game.item.ItemDef;

public class ItemPickedEvent implements GameEvent {
  public ItemDef item;

  public boolean fromShop;

  public String questId;

  @Override
  public void reset() {
    item = null;
    fromShop = false;
    questId = null;
  }
}
