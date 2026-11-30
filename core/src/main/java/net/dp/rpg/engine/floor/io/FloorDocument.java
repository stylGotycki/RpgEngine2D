package net.dp.rpg.engine.floor.io;

import java.util.List;
import net.dp.rpg.engine.floor.settings.FloorSettings;

public record FloorDocument(int format, String generator, String content, String archetype, long seed,
    String descriptor, int attempt, FloorSettings settings, List<String> preview, List<RoomDoc> rooms,
    List<DoorDoc> doors, List<QuestDoc> quests, StateDoc state) {
  public static final int FORMAT = 2;

  public FloorDocument {
    preview = List.copyOf(preview);
    rooms = List.copyOf(rooms);
    doors = List.copyOf(doors);
    quests = List.copyOf(quests);
  }

}
