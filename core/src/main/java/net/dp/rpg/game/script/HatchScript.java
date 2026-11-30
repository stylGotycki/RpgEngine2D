package net.dp.rpg.game.script;

import com.badlogic.gdx.math.Vector2;
import net.dp.rpg.engine.component.TransformComponent;
import net.dp.rpg.engine.core.Engine;
import net.dp.rpg.engine.core.EntityScript;
import net.dp.rpg.engine.event.GameEvent;
import net.dp.rpg.engine.event.GameEventListener;
import net.dp.rpg.game.event.GameMessageEvent;
import net.dp.rpg.game.event.InteractEvent;

public class HatchScript extends EntityScript implements GameEventListener {
  public static final float HALF_SIZE = 1f;

  private final int player;

  private final float centerX;

  private final float centerY;

  private final boolean lastFloor;

  private final Runnable descend;

  private boolean inside;

  private boolean used;

  public HatchScript(int player, float centerX, float centerY, boolean lastFloor, Runnable descend) {
    this.player = player;
    this.centerX = centerX;
    this.centerY = centerY;
    this.lastFloor = lastFloor;
    this.descend = descend;
  }

  public static boolean covers(float centerX, float centerY, float x, float y) {
    return Math.abs(x - centerX) <= HALF_SIZE && Math.abs(y - centerY) <= HALF_SIZE;
  }

  @Override
  public void update(float delta) {
    if (used) {
      return;
    }

    boolean now = playerOnHatch();

    if (now && !inside) {
      Engine.eventBus.publish(GameMessageEvent.class,
          e -> e.text = lastFloor ? "[E] Leave the dungeon" : "[E] Go down to the next floor");
    }
    inside = now;
  }

  @Override
  public void onEvent(GameEvent event) {
    if (!(event instanceof InteractEvent) || used || getScene() == null || getEngine().getActiveScene() != getScene()
        || !playerOnHatch()) {
      return;
    }

    used = true;
    Engine.eventBus.unsubscribe(this, InteractEvent.class);
    descend.run();
  }

  private boolean playerOnHatch() {
    TransformComponent transform = getScene().getComponentStorage(TransformComponent.class).getByEntity(player);

    if (transform == null) {
      return false;
    }

    Vector2 at = transform.position;
    return covers(centerX, centerY, at.x, at.y);
  }
}
