package net.dp.rpg.engine.floor.shape;

import java.util.ArrayList;
import java.util.List;

public final class ShapePoolBuilder {
  private final String id;

  private final List<ShapeEntry> entries = new ArrayList<>();

  ShapePoolBuilder(String id) {
    this.id = id;
  }

  public ShapePoolBuilder with(RoomShapeDef shape, double weight) {
    return with(shape, weight, 0.0);
  }

  public ShapePoolBuilder with(RoomShapeDef shape, double weight, double holeRoomChance) {
    entries.add(new ShapeEntry(shape, weight, holeRoomChance));

    return this;
  }

  public ShapePool build() {
    if (entries.isEmpty()) {
      throw new IllegalArgumentException("Shape pool must not be empty: " + id);
    }

    return new ShapePool(id, entries);
  }
}
