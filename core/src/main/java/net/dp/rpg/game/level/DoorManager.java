package net.dp.rpg.game.level;

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.IntMap;
import net.dp.rpg.engine.content.ContentTags;
import net.dp.rpg.engine.core.Engine;
import net.dp.rpg.engine.event.GameEvent;
import net.dp.rpg.engine.event.GameEventListener;
import net.dp.rpg.engine.floor.type.RoomType;
import net.dp.rpg.game.event.EnemyKilledEvent;
import net.dp.rpg.game.event.EnterRoomEvent;
import net.dp.rpg.game.event.GameMessageEvent;
import net.dp.rpg.game.script.DoorScript;

public class DoorManager implements GameEventListener {
  public static final String SEALED_MESSAGE = "There is no way back!";

  public static final String VAULT_LOCKED_MESSAGE = "The vault is locked. Look around the floor for its key.";

  public static final String VAULT_OPENED_MESSAGE = "The key turns in the lock. The vault is open.";

  private static final float TWIN_DISTANCE = 1.5f;

  private final IntMap<Array<DoorScript>> roomDoors = new IntMap<>();
  private final TileFloor floor;
  private final BossDefeatedListener bossDefeated;
  private boolean bossDead;

  public DoorManager(TileFloor floor) {
    this(floor, room -> {
    });
  }

  public DoorManager(TileFloor floor, BossDefeatedListener bossDefeated) {
    this.floor = floor;
    this.bossDefeated = bossDefeated;
  }

  public void addDoor(int roomId, DoorScript door) {
    if (!roomDoors.containsKey(roomId)) {
      roomDoors.put(roomId, new Array<>());
    }
    roomDoors.get(roomId).add(door);
  }

  public void linkTwins() {
    for (IntMap.Entry<Array<DoorScript>> entry : roomDoors) {
      for (DoorScript door : entry.value) {
        Array<DoorScript> others = door.getBehind() == null ? null : roomDoors.get(door.getBehind().id());

        if (others == null) {
          continue;
        }
        for (DoorScript other : others) {
          if (other.getRoomEdge() == door.getRoomEdge().opposite()
              && other.getCenter().dst(door.getCenter()) <= TWIN_DISTANCE) {
            door.setTwin(other);
          }
        }
      }
    }
  }

  @Override
  public void onEvent(GameEvent event) {
    if (event instanceof EnterRoomEvent roomEvent && floor.owns(roomEvent.room)) {
      Array<DoorScript> doors = roomDoors.get(roomEvent.room.id());
      if (doors == null) {
        return;
      }
      boolean bossRoom = roomEvent.room.node().type() == RoomType.BOSS && !bossDead;
      boolean alreadySealed = doors.size > 0 && doors.first().isSealed();
      for (DoorScript door : doors) {
        if (bossRoom) {
          door.seal();
        } else {
          door.close();
        }
      }
      if (bossRoom && !alreadySealed) {
        message(SEALED_MESSAGE);
      }
    } else if (event instanceof EnemyKilledEvent killed && floor.owns(killed.room) && killed.enemy != null
        && ContentTags.BOSS.equals(killed.enemy.id())) {
      if (bossDead) {
        return;
      }
      bossDead = true;
      Array<DoorScript> doors = roomDoors.get(killed.room.id());
      if (doors != null) {
        doors.forEach(DoorScript::unseal);
      }
      bossDefeated.onBossDefeated(killed.room);
    }
  }

  private static void message(String text) {
    Engine.eventBus.publish(GameMessageEvent.class, e -> e.text = text);
  }
}
