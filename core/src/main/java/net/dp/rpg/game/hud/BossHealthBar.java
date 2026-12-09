package net.dp.rpg.game.hud;

import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import net.dp.rpg.engine.event.GameEvent;
import net.dp.rpg.engine.event.GameEventListener;
import net.dp.rpg.game.event.BossHealthChangeEvent;
import net.dp.rpg.game.event.BossRoomEnterEvent;

public class BossHealthBar extends HealthBar implements GameEventListener {
  public BossHealthBar(float max, Skin skin) {
    super(max, skin, "boss-health-bar");
    hide();
  }

  @Override
  public void update(float value) {
    super.update(value);
    if(value <= 0)
      hide();
  }

  public void show() {
    this.setVisible(true);
  }

  public void hide() {
    this.setVisible(false);
  }

  @Override
  public void onEvent(GameEvent event) {
    if (event instanceof BossHealthChangeEvent change) {
      update(change.currentHealth);
    }
    else if (event instanceof BossRoomEnterEvent enter) {
      show();
      setMax(enter.bossHealth);
      update(enter.bossHealth);
    }
  }
}
