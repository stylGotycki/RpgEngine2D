package net.dp.rpg.game.level;

import com.badlogic.gdx.Gdx;
import net.dp.rpg.engine.core.EngineServices;
import net.dp.rpg.engine.core.Scene;
import net.dp.rpg.game.adaptation.GameSession;
import net.dp.rpg.game.item.PlayerStats;
import net.dp.rpg.game.victory.VictoryBuilder;

public final class FloorTransition {
  private FloorTransition() {
  }

  public static void descend(EngineServices engine, Scene scene, GameSession session, PlayerStats stats, int player) {
    Gdx.app.postRunnable(() -> {
      if (engine.getActiveScene() != scene) {
        return;
      }

      PlayerCarry carry = PlayerCarry.capture(scene, player);
      session.finishFloor();

      Scene next = engine.createScene();
      if (session.adaptive().finished()) {
        new VictoryBuilder().build(engine, next, session);
      } else {
        new LevelBuilder(session.nextSeed(), stats, session, carry).build(engine, next);
      }
      engine.switchScene(next);
    });
  }
}
