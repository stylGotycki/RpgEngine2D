package net.dp.rpg.game.event;

import net.dp.rpg.engine.event.GameEvent;

public class SkillWindowToggleEvent implements GameEvent {
  public boolean show;
  public float xPos;
  public float yPos;

  @Override
  public void reset() {
    show = false;
  }
}
