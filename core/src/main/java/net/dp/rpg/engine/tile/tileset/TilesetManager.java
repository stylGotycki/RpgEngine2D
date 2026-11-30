package net.dp.rpg.engine.tile.tileset;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;
import lombok.Getter;
import net.dp.rpg.engine.tile.TileType;
import net.dp.rpg.engine.tile.TileTypeRegistry;

public final class TilesetManager {
  private final TilesetSource source;

  private final TileTypeRegistry typeRegistry;

  private final Map<String, TilesetDefinition> tilesetsById = new LinkedHashMap<>();

  private final Map<String, TilesetDefinition> tilesetsByPath = new LinkedHashMap<>();

  @Getter
  private String activeTilesetId;

  public TilesetManager(TilesetSource source, TileTypeRegistry typeRegistry) {
    if (source == null) {
      throw new IllegalArgumentException("Tileset source must not be null");
    }

    if (typeRegistry == null) {
      throw new IllegalArgumentException("Tile type registry must not be null");
    }

    this.source = source;
    this.typeRegistry = typeRegistry;
  }

  public TilesetDefinition load(String internalPath) {
    String path = normalizePath(internalPath);
    TilesetDefinition cached = tilesetsByPath.get(path);

    if (cached != null) {
      return cached;
    }

    LoadedTileset loaded = source.load(path);
    TilesetDefinition definition = loaded.definition();

    TilesetDefinition conflicting = tilesetsById.get(definition.id());

    if (conflicting != null) {
      throw new IllegalArgumentException(
          "Tileset id '%s' is already loaded from '%s'".formatted(definition.id(), conflicting.sourcePath()));
    }

    for (TileType type : loaded.types()) {
      typeRegistry.register(type);
    }

    tilesetsById.put(definition.id(), definition);
    tilesetsByPath.put(path, definition);

    if (activeTilesetId == null) {
      activeTilesetId = definition.id();
    }

    return definition;
  }

  public TilesetDefinition require(String tilesetId) {
    TilesetDefinition definition = tilesetsById.get(tilesetId);

    if (definition == null) {
      throw new NoSuchElementException(
          "Tileset '%s' is not loaded, available: %s".formatted(tilesetId, tilesetsById.keySet()));
    }

    return definition;
  }

  public Optional<TilesetDefinition> find(String tilesetId) {
    return Optional.ofNullable(tilesetsById.get(tilesetId));
  }

  public TilesetDefinition requireActive() {
    if (activeTilesetId == null) {
      throw new IllegalStateException("No active tileset has been selected");
    }

    return require(activeTilesetId);
  }

  public TilesetDefinition activate(String tilesetId, Collection<String> requiredTypeIds) {
    TilesetDefinition definition = require(tilesetId);

    validateCoverage(definition, requiredTypeIds);

    activeTilesetId = tilesetId;

    return definition;
  }

  public TilesetDefinition activate(String tilesetId) {
    return activate(tilesetId, List.of());
  }

  public void validateCoverage(String tilesetId, Collection<String> requiredTypeIds) {
    validateCoverage(require(tilesetId), requiredTypeIds);
  }

  public Set<String> toTypeIds(Collection<Integer> runtimeIds) {
    Set<String> typeIds = new LinkedHashSet<>();

    runtimeIds.forEach(runtimeId -> typeIds.add(typeRegistry.require(runtimeId).id()));

    return typeIds;
  }

  public List<TilesetDefinition> getLoaded() {
    return List.copyOf(tilesetsById.values());
  }

  public int size() {
    return tilesetsById.size();
  }

  public void clear() {
    tilesetsById.clear();
    tilesetsByPath.clear();
    activeTilesetId = null;
  }

  private static void validateCoverage(TilesetDefinition definition, Collection<String> requiredTypeIds) {
    if (requiredTypeIds == null || requiredTypeIds.isEmpty()) {
      return;
    }

    List<String> missing = definition.binding().findMissing(requiredTypeIds);

    if (!missing.isEmpty()) {
      throw new IllegalStateException(
          "Tileset '%s' does not cover %d tile type(s): %s".formatted(definition.id(), missing.size(), missing));
    }
  }

  private static String normalizePath(String internalPath) {
    if (internalPath == null || internalPath.isBlank()) {
      throw new IllegalArgumentException("Tileset path must not be blank");
    }

    String path = internalPath.trim().replace('\\', '/');

    while (path.startsWith("./")) {
      path = path.substring(2);
    }

    return path;
  }
}
