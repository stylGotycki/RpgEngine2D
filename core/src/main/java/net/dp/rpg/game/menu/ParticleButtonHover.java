package net.dp.rpg.game.menu;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

final class ParticleButtonHover extends ClickListener {
  private final ParticleButton button;

  ParticleButtonHover(ParticleButton button) {
    this.button = button;
  }

  @Override
  public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
    button.hoverEntered();
  }

  @Override
  public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
    button.hoverExited();
  }
}
