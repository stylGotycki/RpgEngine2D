package net.dp.rpg.engine.tile;

import java.util.Map;
import java.util.Set;
import net.dp.rpg.engine.tile.exception.InvalidTileDefinitionException;

public record TileType(String id, TileRole role, TileLayerKind layer, boolean walkable, boolean blocksSight,
    double defaultWeight, Set<String> tags, Map<String, Object> properties) {
  public TileType {
    if (id == null || id.isBlank()) {
      throw InvalidTileDefinitionException.blankField("Tile type id");
    }

    if (role == null) {
      throw InvalidTileDefinitionException.blankField("Tile role of " + id);
    }

    if (layer == null) {
      throw InvalidTileDefinitionException.blankField("Tile layer of " + id);
    }

    if (!Double.isFinite(defaultWeight) || defaultWeight <= 0.0) {
      throw new InvalidTileDefinitionException(
          "Tile weight must be finite and greater than zero: %s = %s".formatted(id, defaultWeight));
    }

    tags = TileValues.tags(tags);
    properties = TileValues.properties(properties);
  }

  public static TileTypeBuilder builder() {
    return new TileTypeBuilder();
  }

  public TileTypeBuilder toBuilder() {
    return new TileTypeBuilder().id(id).role(role).layer(layer).walkable(walkable).blocksSight(blocksSight)
        .defaultWeight(defaultWeight).tags(tags).properties(properties);
  }

  static TileType of(String id, TileRole role, TileLayerKind layer, Boolean walkable, Boolean blocksSight,
      Double defaultWeight, Set<String> tags, Map<String, Object> properties) {
    TileRole resolvedRole = role == null ? TileRole.UNSPECIFIED : role;

    return new TileType(id, resolvedRole, layer == null ? TileLayerKind.GROUND : layer,
        walkable == null ? resolvedRole.isDefaultWalkable() : walkable, blocksSight != null && blocksSight,
        defaultWeight == null ? 1.0 : defaultWeight, tags, properties);
  }

  public boolean hasTag(String tag) {
    return tags.contains(tag);
  }
}
