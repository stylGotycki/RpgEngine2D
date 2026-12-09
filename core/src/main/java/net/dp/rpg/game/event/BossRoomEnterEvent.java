package net.dp.rpg.game.event;

import net.dp.rpg.engine.event.GameEvent;

public class BossRoomEnterEvent implements GameEvent {
  public int bossHealth;

  @Override
  public void reset() {
    bossHealth = 700;
  }
}
