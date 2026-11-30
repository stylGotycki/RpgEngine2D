package net.dp.rpg.engine.floor.shape;

import java.util.Collection;
import java.util.List;
import java.util.NoSuchElementException;

public final class ShapePool {
  private final String id;

  private final List<ShapeEntry> entries;

  ShapePool(String id, List<ShapeEntry> entries) {
    this.id = id;
    this.entries = List.copyOf(entries);
  }

  public static ShapePoolBuilder named(String id) {
    return new ShapePoolBuilder(id);
  }

  public String id() {
    return id;
  }

  public List<ShapeEntry> entries() {
    return entries;
  }

  public double holeRoomChanceOf(RoomShapeDef shape) {
    return entries.stream().filter(entry -> entry.shape() == shape).mapToDouble(ShapeEntry::holeRoomChance).findFirst()
        .orElse(0.0);
  }

  public boolean contains(RoomShapeDef shape) {
    return entries.stream().anyMatch(entry -> entry.shape() == shape);
  }

  public ShapeEntry smallest() {
    return entries.stream().min((first, second) -> Integer.compare(first.shape().size(), second.shape().size()))
        .orElseThrow(() -> new NoSuchElementException("Shape pool has no entries"));
  }

  public ShapePool restrictedTo(Collection<String> allowedShapeIds) {
    List<ShapeEntry> kept = entries.stream().filter(entry -> allowedShapeIds.contains(entry.shape().id())).toList();

    if (kept.isEmpty()) {
      throw new IllegalArgumentException("Pool %s has no shape left after restriction".formatted(id));
    }

    return new ShapePool(id, kept);
  }

  @Override
  public String toString() {
    return "pool %s(%d shapes)".formatted(id, entries.size());
  }

}
