package net.dp.rpg.engine.floor.io;

import java.util.List;

public record StateDoc(List<String> visited, List<String> cleared, List<String> opened) {
  public StateDoc {
    visited = List.copyOf(visited);
    cleared = List.copyOf(cleared);
    opened = List.copyOf(opened);
  }

  public static StateDoc empty() {
    return new StateDoc(List.of(), List.of(), List.of());
  }

  public boolean isEmpty() {
    return visited.isEmpty() && cleared.isEmpty() && opened.isEmpty();
  }
}
