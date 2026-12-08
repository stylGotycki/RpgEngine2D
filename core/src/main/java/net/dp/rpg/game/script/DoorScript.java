package net.dp.rpg.game.script;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Fixture;
import lombok.Getter;
import lombok.Setter;
import net.dp.rpg.engine.core.EntityScript;
import net.dp.rpg.engine.tile.room.Direction;
import net.dp.rpg.game.level.TileRoom;

public class DoorScript extends EntityScript {
  @Getter
  private final TileRoom room;
  @Getter
  private final Direction roomEdge;
  @Getter
  private boolean closed = true;

  @Getter
  private boolean locked;

  @Getter
  private boolean sealed;
  private final Fixture fixture;

  @Getter
  private final Vector2 center;

  @Getter
  private final TileRoom behind;

  @Getter
  @Setter
  private DoorScript twin;

  public DoorScript(TileRoom room, Direction roomEdge, Fixture fixture, boolean locked, Vector2 center,
      TileRoom behind) {
    this.room = room;
    this.behind = behind;
    this.center = new Vector2(center);
    this.roomEdge = roomEdge;
    this.fixture = fixture;
    this.locked = locked;
  }

  @Override
  public void update(float delta) {
  }

  public boolean open() {
    if (locked || sealed) {
      return false;
    }
    closed = false;
    fixture.setSensor(true);
    return true;
  }

  public void unlock() {
    locked = false;
    if (twin != null) {
      twin.locked = false;
    }
  }

  public void seal() {
    sealed = true;
    close();
  }

  public void unseal() {
    sealed = false;
  }

  public void close() {
    closed = true;
    fixture.setSensor(false);
  }
}
