package net.dp.rpg.game.script;

import net.dp.rpg.engine.core.Scene;
import net.dp.rpg.engine.core.SceneScript;
import net.dp.rpg.engine.event.GameEvent;
import net.dp.rpg.engine.event.GameEventListener;
import net.dp.rpg.game.event.PlayerDeathEvent;
import net.dp.rpg.game.menu.MenuBuilder;

public class LevelScript extends SceneScript implements GameEventListener {
  float afterPlayerDeadTime = 1;
  boolean playerDeath = false;

  @Override
  public void update(float delta) {
    if (playerDeath) {
      afterPlayerDeadTime -= delta;
      if (afterPlayerDeadTime <= 0) {
        MenuBuilder menuBuilder = new MenuBuilder();
        Scene scene = getEngine().createScene();
        menuBuilder.build(getEngine(), scene);
        getEngine().switchScene(scene);
      }
    }
  }

  @Override
  public void onEvent(GameEvent event) {
    if (event instanceof PlayerDeathEvent e) {
      playerDeath = true;
    }
  }
}
