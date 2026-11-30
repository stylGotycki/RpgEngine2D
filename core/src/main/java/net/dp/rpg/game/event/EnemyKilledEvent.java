package net.dp.rpg.game.event;

import net.dp.rpg.engine.event.GameEvent;
import net.dp.rpg.game.enemy.EnemyDef;
import net.dp.rpg.game.level.TileRoom;

public class EnemyKilledEvent implements GameEvent {
  public EnemyDef enemy;

  public TileRoom room;

  @Override
  public void reset() {
    enemy = null;
    room = null;
  }
}
