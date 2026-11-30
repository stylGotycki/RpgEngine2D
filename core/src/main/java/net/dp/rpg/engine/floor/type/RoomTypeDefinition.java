package net.dp.rpg.engine.floor.type;

import net.dp.rpg.engine.floor.shape.ShapePool;
import net.dp.rpg.engine.floor.type.policy.Disabled;
import net.dp.rpg.engine.floor.type.policy.FillerWeight;
import net.dp.rpg.engine.floor.type.policy.TypePolicy;

public record RoomTypeDefinition(RoomType type, TypePolicy policy, ShapePool shapes, AbilityPhase phase,
    SlotPreference slot, boolean relocatable) {
  public static RoomTypeDefinition filler(RoomType type, double weight) {
    return new RoomTypeDefinition(type, new FillerWeight(weight), null, AbilityPhase.TRUNK, SlotPreference.ANY, false);
  }

  public ShapePool shapesOr(ShapePool fallback) {
    return shapes == null ? fallback : shapes;
  }

  public boolean isFiller() {
    return policy instanceof FillerWeight;
  }

  public boolean isDisabled() {
    return policy instanceof Disabled;
  }

  public double fillerWeight() {
    return policy instanceof FillerWeight(double weight) ? weight : 0.0;
  }
}
