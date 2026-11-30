package net.dp.rpg.engine.floor.io;

import java.util.List;

public record RoomDoc(String at, List<String> cells, String shape, int rot, String type, String phase, String quest) {
  public RoomDoc {
    cells = List.copyOf(cells);
  }
}
