package net.dp.rpg.engine.interior.prefab;

import java.util.List;
import java.util.Map;
import net.dp.rpg.engine.floor.type.RoomType;

public final class DefaultInteriorTypes {
  public static final String POWER_CORE = "power.core";

  private DefaultInteriorTypes() {
  }

  public static Map<RoomType, List<PrefabRequirement>> catalog() {
    List<PrefabRequirement> structures = List.of(PrefabRequirement.optional("structure.pillar", 4, 0.3),
        PrefabRequirement.optional("structure.hut", 1, 0.1), PrefabRequirement.optional("structure.stall", 1, 0.1),
        PrefabRequirement.optional("structure.pit", 2, 0.25), PrefabRequirement.optional("structure.stream", 1, 0.2));

    return Map.of(RoomType.SHOP, List.of(PrefabRequirement.required("shop.counter")), RoomType.POWER_FIELD,
        List.of(PrefabRequirement.required(POWER_CORE)), RoomType.NORMAL, structures, RoomType.EMPTY,
        List.of(PrefabRequirement.optional("structure.pillar", 4, 0.3),
            PrefabRequirement.optional("structure.stream", 1, 0.2)));
  }
}
