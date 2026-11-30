package net.dp.rpg.game.event;

import net.dp.rpg.engine.event.GameEvent;
import net.dp.rpg.game.item.SkillType;

public class SkillPointUsedEvent implements GameEvent {
  public SkillType skillType;
  public int level;

  @Override
  public void reset() {
    skillType = null;
    level = 0;
  }
}
