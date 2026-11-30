package net.dp.rpg.game.script;

import com.badlogic.gdx.graphics.OrthographicCamera;
import net.dp.rpg.engine.component.BoundingComponent;
import net.dp.rpg.engine.component.CameraComponent;
import net.dp.rpg.engine.component.FollowComponent;
import net.dp.rpg.engine.core.EntityScript;
import net.dp.rpg.engine.event.GameEvent;
import net.dp.rpg.engine.event.GameEventListener;
import net.dp.rpg.engine.tile.room.RoomGeometry;
import net.dp.rpg.game.event.EnterRoomEvent;
import net.dp.rpg.game.level.TileRoom;

public class CameraScript extends EntityScript implements GameEventListener {
  private int target;

  public CameraScript(int target) {
    this.target = target;
  }

  @Override
  public void update(float delta) {
    BoundingComponent bounds = getComponent(BoundingComponent.class);
    FollowComponent follow = getComponent(FollowComponent.class);
    if (bounds.isInside) {
      follow.targetEntity = target;
    } else {
      follow.targetEntity = -1;
    }
  }

  @Override
  public void onEvent(GameEvent event) {
    if (event instanceof EnterRoomEvent roomEvent) {
      OrthographicCamera camera = getComponent(CameraComponent.class).camera;

      TileRoom room = roomEvent.room;

      BoundingComponent bounds = getComponent(BoundingComponent.class);
      float minX = room.origin().x() * RoomGeometry.CELL_WIDTH;
      float minY = room.origin().y() * RoomGeometry.CELL_HEIGHT;
      bounds.set(minX, minY, minX + getScene().getTileMap().width(), minY + getScene().getTileMap().height(),
          camera.viewportWidth, camera.viewportHeight);
    }
  }
}
