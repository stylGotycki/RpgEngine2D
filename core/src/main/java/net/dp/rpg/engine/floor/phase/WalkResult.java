package net.dp.rpg.engine.floor.phase;

import java.util.List;
import net.dp.rpg.engine.floor.graph.FloorGraph;
import net.dp.rpg.engine.tile.room.RoomCell;

public record WalkResult(FloorGraph graph, int rooms, int steps, List<RoomCell> path, WalkStopReason reason) {
  public WalkResult {
    path = List.copyOf(path);
  }
}
