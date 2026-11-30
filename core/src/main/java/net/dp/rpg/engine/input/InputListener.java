package net.dp.rpg.engine.input;

public interface InputListener {
  boolean keyDown(int keycode);

  boolean keyUp(int keycode);
}
