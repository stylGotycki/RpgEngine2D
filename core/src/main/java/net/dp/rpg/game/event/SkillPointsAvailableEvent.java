package net.dp.rpg.game.event;

import net.dp.rpg.engine.event.GameEvent;

public class SkillPointsAvailableEvent implements GameEvent {
  public int skillPoints;

  @Override
  public void reset() {
    skillPoints = 0;
  }
}
