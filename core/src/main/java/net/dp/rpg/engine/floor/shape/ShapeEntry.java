package net.dp.rpg.engine.floor.shape;

public record ShapeEntry(RoomShapeDef shape, double weight, double holeRoomChance) {
  public ShapeEntry {
    if (!Double.isFinite(weight) || weight <= 0.0) {
      throw new IllegalArgumentException("Shape weight must be greater than zero: " + shape.id());
    }

    if (holeRoomChance < 0.0 || holeRoomChance > 1.0) {
      throw new IllegalArgumentException("holeRoomChance must be within 0..1: " + shape.id());
    }
  }
}
