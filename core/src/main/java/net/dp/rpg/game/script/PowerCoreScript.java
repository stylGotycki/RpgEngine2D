package net.dp.rpg.game.script;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import net.dp.rpg.engine.component.ScriptComponent;
import net.dp.rpg.engine.component.TransformComponent;
import net.dp.rpg.engine.core.Engine;
import net.dp.rpg.engine.core.EntityScript;
import net.dp.rpg.engine.event.GameEvent;
import net.dp.rpg.engine.event.GameEventListener;
import net.dp.rpg.game.event.GameMessageEvent;
import net.dp.rpg.game.event.InteractEvent;

public class PowerCoreScript extends EntityScript implements GameEventListener {
  public static final String HINT = "[[E] Draw power from the altar";

  public static final String GRANTED = "The altar grants you a skill point. Press X to spend it.";

  public static final String SPENT = "The altar is silent. Its power is spent.";

  private final int player;

  private final Rectangle area;

  private boolean inside;

  private boolean used;

  public PowerCoreScript(int player, Rectangle area) {
    this.player = player;
    this.area = new Rectangle(area);
  }

  public boolean isUsed() {
    return used;
  }

  @Override
  public void update(float delta) {
    boolean now = playerAtAltar();

    if (now && !inside) {
      message(used ? SPENT : HINT);
    }
    inside = now;
  }

  @Override
  public void onEvent(GameEvent event) {
    if (!(event instanceof InteractEvent) || used || getScene() == null || getEngine().getActiveScene() != getScene()
        || !playerAtAltar()) {
      return;
    }

    ScriptComponent component = getScene().getComponentStorage(ScriptComponent.class).getByEntity(player);

    if (component == null || !(component.script instanceof PlayerScript playerScript)) {
      return;
    }

    used = true;
    Engine.eventBus.unsubscribe(this, InteractEvent.class);
    playerScript.addSkillPoint();
    message(GRANTED);
  }

  private boolean playerAtAltar() {
    TransformComponent transform = getScene().getComponentStorage(TransformComponent.class).getByEntity(player);

    if (transform == null) {
      return false;
    }

    Vector2 at = transform.position;
    return area.contains(at.x, at.y);
  }

  private static void message(String text) {
    Engine.eventBus.publish(GameMessageEvent.class, e -> e.text = text);
  }
}
