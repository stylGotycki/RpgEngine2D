package net.dp.rpg.engine.tile.tiled;

import java.util.Arrays;
import java.util.Map;
import java.util.TreeMap;
import net.dp.rpg.engine.tile.TileTypeRegistry;
import net.dp.rpg.engine.tile.exception.InvalidTiledFormatException;
import net.dp.rpg.engine.tile.tileset.TilesetDefinition;

public final class GidResolverBuilder {
  private final TileTypeRegistry registry;

  private final Map<Integer, Integer> runtimeIdByGid = new TreeMap<>();

  GidResolverBuilder(TileTypeRegistry registry) {
    this.registry = registry;
  }

  public GidResolverBuilder add(int firstGid, TilesetDefinition tileset) {
    Map<Integer, String> typeIdByLocalId = tileset.binding().typeIdByLocalId();

    typeIdByLocalId
        .forEach((localId, typeId) -> runtimeIdByGid.put(firstGid + localId, registry.requireRuntimeId(typeId)));

    return this;
  }

  public GidResolver build() {
    if (runtimeIdByGid.isEmpty()) {
      throw new InvalidTiledFormatException("Map references no usable tileset");
    }

    int maxGid = ((TreeMap<Integer, Integer>) runtimeIdByGid).lastKey();
    int[] lookup = new int[maxGid + 1];

    Arrays.fill(lookup, GidResolver.UNMAPPED);
    runtimeIdByGid.forEach((gid, runtimeId) -> lookup[gid] = runtimeId);

    return new GidResolver(lookup);
  }
}
