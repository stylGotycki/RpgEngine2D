package net.dp.rpg.game.event;

import net.dp.rpg.engine.event.GameEvent;
import net.dp.rpg.game.item.ItemDef;

public class ItemHoverEvent implements GameEvent {
  public ItemDef item;

  public boolean fromShop;

  @Override
  public void reset() {
    item = null;
    fromShop = false;
  }
}
