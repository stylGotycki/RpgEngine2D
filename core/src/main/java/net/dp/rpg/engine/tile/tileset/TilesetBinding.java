package net.dp.rpg.engine.tile.tileset;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public record TilesetBinding(Map<String, List<Integer>> localIdsByTypeId) {
  public TilesetBinding {
    if (localIdsByTypeId == null || localIdsByTypeId.isEmpty()) {
      throw new IllegalArgumentException("Tileset binding must not be empty");
    }

    localIdsByTypeId = deepCopy(localIdsByTypeId);
  }

  public static TilesetBindingBuilder builder() {
    return new TilesetBindingBuilder();
  }

  public boolean covers(String tileTypeId) {
    return localIdsByTypeId.containsKey(tileTypeId);
  }

  public List<Integer> variants(String tileTypeId) {
    return localIdsByTypeId.getOrDefault(tileTypeId, List.of());
  }

  public int localId(String tileTypeId) {
    List<Integer> variants = requireVariants(tileTypeId);

    return variants.getFirst();
  }

  public int localId(String tileTypeId, int x, int y, long seed) {
    List<Integer> variants = requireVariants(tileTypeId);

    if (variants.size() == 1) {
      return variants.getFirst();
    }

    return variants.get(variantIndex(variants.size(), x, y, seed));
  }

  public List<String> findMissing(Iterable<String> requiredTypeIds) {
    return StreamSupport.stream(requiredTypeIds.spliterator(), false).filter(typeId -> !covers(typeId))
        .collect(Collectors.toCollection(ArrayList::new));
  }

  public int size() {
    return localIdsByTypeId.size();
  }

  private List<Integer> requireVariants(String tileTypeId) {
    List<Integer> variants = localIdsByTypeId.get(tileTypeId);

    if (variants == null) {
      throw new IllegalArgumentException("Tileset binding has no entry for tile type: " + tileTypeId);
    }

    return variants;
  }

  public static int variantIndex(int variantCount, int x, int y, long seed) {
    long hash = seed * 0x9e3779b97f4a7c15L + x;

    hash = hash * 0x9e3779b97f4a7c15L + y;
    hash ^= hash >>> 33;
    hash *= 0xff51afd7ed558ccdL;
    hash ^= hash >>> 33;

    return Math.floorMod(hash, variantCount);
  }

  private static Map<String, List<Integer>> deepCopy(Map<String, List<Integer>> source) {
    Map<String, List<Integer>> result = new LinkedHashMap<>();

    source.forEach((typeId, localIds) -> {
      if (typeId == null || typeId.isBlank()) {
        throw new IllegalArgumentException("Bound tile type id must not be blank");
      }

      if (localIds == null || localIds.isEmpty()) {
        throw new IllegalArgumentException("Tile type '%s' has no local ids bound".formatted(typeId));
      }

      result.put(typeId, List.copyOf(localIds));
    });

    return Collections.unmodifiableMap(result);
  }

  public Map<Integer, String> typeIdByLocalId() {
    Map<Integer, String> result = new LinkedHashMap<>();

    localIdsByTypeId.forEach((typeId, localIds) -> localIds.forEach(localId -> result.put(localId, typeId)));

    return Collections.unmodifiableMap(result);
  }

}
