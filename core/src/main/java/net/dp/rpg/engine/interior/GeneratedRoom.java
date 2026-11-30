package net.dp.rpg.engine.interior;

import net.dp.rpg.engine.floor.RoomBlueprint;
import net.dp.rpg.engine.interior.pass.RoomCanvas;
import net.dp.rpg.engine.tile.TileMapData;
import net.dp.rpg.engine.wfc.WfcState;

public record GeneratedRoom(RoomBlueprint blueprint, RoomCanvas canvas, WfcState ground, TileMapData map,
    GeneratedRoomStatus status, int roomAttempts, String note) {
  public boolean isFallback() {
    return status == GeneratedRoomStatus.FALLBACK;
  }

  public boolean wasRetried() {
    return status == GeneratedRoomStatus.GENERATED && roomAttempts > 1;
  }
}
