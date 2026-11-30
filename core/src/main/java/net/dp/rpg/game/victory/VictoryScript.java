package net.dp.rpg.game.victory;

import com.badlogic.gdx.Input;
import net.dp.rpg.engine.core.Scene;
import net.dp.rpg.engine.core.SceneScript;
import net.dp.rpg.engine.input.InputListener;
import net.dp.rpg.game.menu.MenuBuilder;

public class VictoryScript extends SceneScript implements InputListener {
  @Override
  public void update(float delta) {
  }

  @Override
  public boolean keyDown(int keyCode) {
    if (keyCode != Input.Keys.ENTER && keyCode != Input.Keys.NUMPAD_ENTER) {
      return false;
    }

    Scene menu = getEngine().createScene();
    new MenuBuilder().build(getEngine(), menu);
    getEngine().switchScene(menu);
    return true;
  }

  @Override
  public boolean keyUp(int keyCode) {
    return false;
  }
}
