package net.dp.rpg.engine.floor.type;

import java.util.List;
import net.dp.rpg.engine.floor.shape.ShapePools;
import net.dp.rpg.engine.floor.type.policy.Disabled;
import net.dp.rpg.engine.floor.type.policy.Exactly;
import net.dp.rpg.engine.floor.type.policy.PerFloorChance;

public final class DefaultRoomTypes {
  private DefaultRoomTypes() {
  }

  public static List<RoomTypeDefinition> catalog() {
    return List.of(
        new RoomTypeDefinition(RoomType.START, new Exactly(1), ShapePools.CHAMBER, AbilityPhase.TRUNK,
            SlotPreference.ANY, false),
        new RoomTypeDefinition(RoomType.BOSS, new Exactly(1), ShapePools.ARENA, AbilityPhase.APPENDIX,
            SlotPreference.CRITICAL_TERMINAL, false),
        new RoomTypeDefinition(RoomType.MINIBOSS, new PerFloorChance(0.30), ShapePools.ARENA,
            AbilityPhase.RETROSPECTIVE, SlotPreference.CRITICAL_MIDPOINT, false),
        new RoomTypeDefinition(RoomType.SHOP, new Exactly(1), ShapePools.CHAMBER, AbilityPhase.APPENDIX,
            SlotPreference.BRANCH_TERMINAL, true),
        new RoomTypeDefinition(RoomType.POWER_FIELD, new Exactly(1), ShapePools.CHAMBER, AbilityPhase.TRUNK,
            SlotPreference.ANY, false),
        new RoomTypeDefinition(RoomType.VAULT, new Disabled(), ShapePools.CHAMBER, AbilityPhase.HOLE,
            SlotPreference.HOLE, false),
        RoomTypeDefinition.filler(RoomType.NORMAL, 0.70), RoomTypeDefinition.filler(RoomType.PUZZLE, 0.20),
        RoomTypeDefinition.filler(RoomType.EMPTY, 0.05), RoomTypeDefinition.filler(RoomType.COLLECTIBLE, 0.05));
  }
}
