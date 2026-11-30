package net.dp.rpg.engine.floor.io;

import java.util.List;

public record QuestDoc(String id, List<String> rooms) {
  public QuestDoc {
    rooms = List.copyOf(rooms);
  }
}
