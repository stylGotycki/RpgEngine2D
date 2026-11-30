package net.dp.rpg.engine.content;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.stream.Collectors;
import net.dp.rpg.engine.floor.graph.RoomNode;

public final class FloorContent {
  private final Map<RoomNode, RoomContent> rooms;

  FloorContent(Map<RoomNode, RoomContent> rooms) {
    this.rooms = new IdentityHashMap<>(rooms);
  }

  public RoomContent of(RoomNode room) {
    return rooms.getOrDefault(room, RoomContent.EMPTY);
  }

  public int total(ContentKind kind) {
    return rooms.values().stream().mapToInt(content -> content.count(kind)).sum();
  }

  public Map<ContentKind, Integer> totals() {
    return Arrays.stream(ContentKind.values()).collect(
        Collectors.toMap(kind -> kind, this::total, (first, second) -> first, () -> new EnumMap<>(ContentKind.class)));
  }
}
