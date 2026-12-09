package net.dp.rpg.game.hud;

import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import net.dp.rpg.engine.event.GameEvent;
import net.dp.rpg.engine.event.GameEventListener;
import net.dp.rpg.game.event.PlayerHealthChangeEvent;

public class PlayerHealthBar extends HealthBar implements GameEventListener {
  public PlayerHealthBar(float max, Skin skin) {
    super(max, skin, "health-bar");

  }

  @Override
  public void onEvent(GameEvent event) {
    if (event instanceof PlayerHealthChangeEvent change) {
      update(change.currentHealth);
    }
  }
}
