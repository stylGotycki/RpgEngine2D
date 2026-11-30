package net.dp.rpg.demo.adaptation;

import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;

final class TouchReleaseAction extends InputListener {
  private final Runnable action;

  TouchReleaseAction(Runnable action) {
    this.action = action;
  }

  @Override
  public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
    return true;
  }

  @Override
  public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
    action.run();
  }
}
