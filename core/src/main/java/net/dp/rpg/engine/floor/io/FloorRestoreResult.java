package net.dp.rpg.engine.floor.io;

import java.util.List;
import net.dp.rpg.engine.floor.QuestBundle;
import net.dp.rpg.engine.floor.graph.FloorGraph;
import net.dp.rpg.engine.floor.graph.RoomNode;
import net.dp.rpg.engine.floor.type.RoomType;

public record FloorRestoreResult(FloorGraph graph, List<QuestBundle> quests, List<String> warnings) {
  public FloorRestoreResult {
    quests = List.copyOf(quests);
    warnings = List.copyOf(warnings);
  }

  public RoomNode boss() {
    return graph.rooms().stream().filter(room -> room.type() == RoomType.BOSS).findFirst().orElse(null);
  }
}
