package net.dp.rpg.engine.interior.corpus;

import net.dp.rpg.engine.tile.TileMapData;
import net.dp.rpg.engine.tile.TileTypeRegistry;

public final class CorpusScanner {
  public static final String ROOM_TYPE_PROPERTY = "roomType";

  public static final String ROOM_SHAPE_PROPERTY = "roomShape";

  public static final String PREFAB_TYPE = "PREFAB";

  public static final String ACCESS_TYPE = "ACCESS";

  public static final String PREFAB_GROUP_PROPERTY = "prefab";

  static final float GRID_TOLERANCE = 1e-3f;

  private final TileTypeRegistry types;

  public CorpusScanner(TileTypeRegistry types) {
    if (types == null) {
      throw new IllegalArgumentException("Tile type registry must not be null");
    }

    this.types = types;
  }

  public CorpusScanResult scan(String source, TileMapData map) {
    return new CorpusScan(types, source, map).run();
  }

}
