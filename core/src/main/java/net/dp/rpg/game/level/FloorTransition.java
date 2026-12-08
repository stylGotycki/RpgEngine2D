package net.dp.rpg.game.level;

import com.badlogic.gdx.Gdx;
import net.dp.rpg.engine.core.Engine;
import net.dp.rpg.engine.core.EngineServices;
import net.dp.rpg.engine.core.Scene;
import net.dp.rpg.game.adaptation.GameSession;
import net.dp.rpg.game.event.GameMessageEvent;
import net.dp.rpg.game.item.PlayerStats;
import net.dp.rpg.game.victory.VictoryBuilder;

public final class FloorTransition {
  public static final String LOST_KEY_MESSAGE = "Your unused vault key crumbled to dust.";

  private FloorTransition() {
  }

  public static void descend(EngineServices engine, Scene scene, GameSession session, PlayerStats stats, int player) {
    Gdx.app.postRunnable(() -> {
      if (engine.getActiveScene() != scene) {
        return;
      }

      PlayerCarry carry = PlayerCarry.capture(scene, player);
      int lostKeys = stats.discardKeys();
      session.finishFloor();

      Scene next = engine.createScene();
      if (session.adaptive().finished()) {
        new VictoryBuilder().build(engine, next, session);
      } else {
        new LevelBuilder(session.nextSeed(), stats, session, carry).build(engine, next);
      }
      engine.switchScene(next);

      if (lostKeys > 0 && !session.adaptive().finished()) {
        Engine.eventBus.publish(GameMessageEvent.class, e -> e.text = LOST_KEY_MESSAGE);
      }
    });
  }
}
