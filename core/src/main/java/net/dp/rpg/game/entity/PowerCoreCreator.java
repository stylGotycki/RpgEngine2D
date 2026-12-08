package net.dp.rpg.game.entity;

import com.badlogic.gdx.math.Rectangle;
import net.dp.rpg.engine.component.ScriptComponent;
import net.dp.rpg.engine.core.Engine;
import net.dp.rpg.engine.core.Scene;
import net.dp.rpg.engine.interior.corpus.CorpusScanner;
import net.dp.rpg.engine.interior.prefab.DefaultInteriorTypes;
import net.dp.rpg.engine.tile.room.RoomGeometry;
import net.dp.rpg.game.event.InteractEvent;
import net.dp.rpg.game.level.TileFloor;
import net.dp.rpg.game.level.TileRoom;
import net.dp.rpg.game.script.PowerCoreScript;

public class PowerCoreCreator {
  private static final int FALLBACK_RADIUS = 1;

  private final Scene scene;

  private final TileFloor floor;

  public PowerCoreCreator(Scene scene, TileFloor floor) {
    this.scene = scene;
    this.floor = floor;
  }

  public PowerCoreScript create(TileRoom room, int player) {
    PowerCoreScript script = new PowerCoreScript(player, area(room));
    int logic = scene.createEntity();
    scene.addComponent(logic, new ScriptComponent(script));
    Engine.eventBus.subscribe(script, InteractEvent.class);

    return script;
  }

  public Rectangle area(TileRoom room) {
    float originX = room.origin().x() * RoomGeometry.CELL_WIDTH;
    float originY = room.origin().y() * RoomGeometry.CELL_HEIGHT;

    return room.map().findObjects(CorpusScanner.PREFAB_TYPE).stream()
        .filter(object -> object.name().equals(DefaultInteriorTypes.POWER_CORE)).findFirst()
        .map(core -> new Rectangle(originX + core.x(), originY + core.y(), core.width(), core.height()))
        .orElseGet(() -> fallback(room, originX, originY));
  }

  private Rectangle fallback(TileRoom room, float originX, float originY) {
    int[] center = floor.walkableTileNear(room, RoomGeometry.CELL_WIDTH / 2, RoomGeometry.CELL_HEIGHT / 2);
    int size = 2 * FALLBACK_RADIUS + 1;

    return new Rectangle(originX + center[0] - FALLBACK_RADIUS, originY + center[1] - FALLBACK_RADIUS, size, size);
  }
}
