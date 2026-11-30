package net.dp.rpg.engine.gui;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import java.util.function.Consumer;

public final class ChangeAction extends ChangeListener {
  private final Consumer<Actor> action;

  public ChangeAction(Consumer<Actor> action) {
    this.action = action;
  }

  @Override
  public void changed(ChangeEvent event, Actor actor) {
    action.accept(actor);
  }
}
