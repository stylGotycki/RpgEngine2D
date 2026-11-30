package net.dp.rpg.engine.tile.tileset;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class TilesetBindingBuilder {
  private final Map<String, List<Integer>> localIdsByTypeId = new LinkedHashMap<>();

  private final Set<Integer> usedLocalIds = new LinkedHashSet<>();

  public TilesetBindingBuilder bind(String tileTypeId, int localId) {
    if (tileTypeId == null || tileTypeId.isBlank()) {
      throw new IllegalArgumentException("Bound tile type id must not be blank");
    }

    if (localId < 0) {
      throw new IllegalArgumentException("Local tile id must not be negative: " + localId);
    }

    if (!usedLocalIds.add(localId)) {
      throw new IllegalArgumentException("Local tile id %d is bound twice".formatted(localId));
    }

    localIdsByTypeId.computeIfAbsent(tileTypeId, key -> new ArrayList<>()).add(localId);

    return this;
  }

  public TilesetBinding build() {
    return new TilesetBinding(localIdsByTypeId);
  }
}
