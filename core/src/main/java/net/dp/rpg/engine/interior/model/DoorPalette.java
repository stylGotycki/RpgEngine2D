package net.dp.rpg.engine.interior.model;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import net.dp.rpg.engine.floor.graph.DoorType;
import net.dp.rpg.engine.tile.room.Direction;

public record DoorPalette(Map<DoorType, Map<Direction, Integer>> tokens) {
  public DoorPalette {
    Map<DoorType, Map<Direction, Integer>> copy = new EnumMap<>(DoorType.class);

    tokens.forEach((type, byDirection) -> copy.put(type, Collections.unmodifiableMap(new EnumMap<>(byDirection))));
    tokens = Collections.unmodifiableMap(copy);
  }

  public static DoorPalette of(TileClasses classes, Map<DoorType, Map<Direction, String>> classNames) {
    Map<DoorType, Map<Direction, Integer>> tokens = new EnumMap<>(DoorType.class);

    classNames.forEach((doorType, byDirection) -> {
      Map<Direction, Integer> resolved = new EnumMap<>(Direction.class);

      byDirection.forEach((direction, className) -> resolved.put(direction, classes.tokenOf(className)));
      tokens.put(doorType, resolved);
    });

    return new DoorPalette(tokens);
  }

  public static Map<Direction, String> uniform(String className) {
    Map<Direction, String> byDirection = new EnumMap<>(Direction.class);

    for (Direction direction : Direction.values()) {
      byDirection.put(direction, className);
    }

    return byDirection;
  }

  public int tokenOf(DoorType doorType, Direction direction) {
    Map<Direction, Integer> byDirection = tokens.get(doorType);

    if (byDirection == null) {
      throw new IllegalArgumentException("This motif declares no tile class for door type " + doorType);
    }

    Integer token = byDirection.get(direction);

    if (token == null) {
      throw new IllegalArgumentException(
          "This motif declares no tile class for door type %s facing %s".formatted(doorType, direction));
    }

    return token;
  }
}
