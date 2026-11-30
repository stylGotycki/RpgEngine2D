package net.dp.rpg.engine.interior.pass;

import net.dp.rpg.engine.tile.TileMapData;
import net.dp.rpg.engine.wfc.WfcResult;

public record SkeletonResult(RoomCanvas canvas, WfcResult ground, TileMapData map) {
  public boolean isSolved() {
    return map != null;
  }
}
