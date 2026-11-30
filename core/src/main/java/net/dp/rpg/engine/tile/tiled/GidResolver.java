package net.dp.rpg.engine.tile.tiled;

import net.dp.rpg.engine.tile.TileGrid;
import net.dp.rpg.engine.tile.TileTypeRegistry;
import net.dp.rpg.engine.tile.exception.InvalidTiledFormatException;

public final class GidResolver {
  static final int UNMAPPED = Integer.MIN_VALUE;

  private final int[] runtimeIdByGid;

  GidResolver(int[] runtimeIdByGid) {
    this.runtimeIdByGid = runtimeIdByGid;
  }

  public static GidResolverBuilder builder(TileTypeRegistry registry) {
    return new GidResolverBuilder(registry);
  }

  public int resolve(int gid, String context) {
    if (gid == 0) {
      return TileGrid.EMPTY;
    }

    if (gid < 0 || gid >= runtimeIdByGid.length || runtimeIdByGid[gid] == UNMAPPED) {
      throw new InvalidTiledFormatException(
          "%s uses global tile id %d, which no loaded tileset binds".formatted(context, gid));
    }

    return runtimeIdByGid[gid];
  }

}
