package net.dp.rpg.engine.tile;

import java.util.Map;
import java.util.Set;

public final class TileTypeBuilder {
  private String id;
  private TileRole role;
  private TileLayerKind layer;
  private Boolean walkable;
  private Boolean blocksSight;
  private Double defaultWeight;
  private Set<String> tags;
  private Map<String, Object> properties;

  TileTypeBuilder() {
  }

  public TileTypeBuilder id(String id) {
    this.id = id;
    return this;
  }

  public TileTypeBuilder role(TileRole role) {
    this.role = role;
    return this;
  }

  public TileTypeBuilder layer(TileLayerKind layer) {
    this.layer = layer;
    return this;
  }

  public TileTypeBuilder walkable(Boolean walkable) {
    this.walkable = walkable;
    return this;
  }

  public TileTypeBuilder blocksSight(Boolean blocksSight) {
    this.blocksSight = blocksSight;
    return this;
  }

  public TileTypeBuilder defaultWeight(Double defaultWeight) {
    this.defaultWeight = defaultWeight;
    return this;
  }

  public TileTypeBuilder tags(Set<String> tags) {
    this.tags = tags;
    return this;
  }

  public TileTypeBuilder properties(Map<String, Object> properties) {
    this.properties = properties;
    return this;
  }

  public TileType build() {
    return TileType.of(id, role, layer, walkable, blocksSight, defaultWeight, tags, properties);
  }
}
