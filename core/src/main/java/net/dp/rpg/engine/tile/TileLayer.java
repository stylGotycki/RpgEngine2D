package net.dp.rpg.engine.tile;

import java.util.Locale;

public record TileLayer(String name, TileLayerKind kind, TileGrid grid) {
  public TileLayer {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("Layer name must not be blank");
    }

    if (kind == null) {
      throw new IllegalArgumentException("Layer kind must not be null: " + name);
    }

    if (grid == null) {
      throw new IllegalArgumentException("Layer grid must not be null: " + name);
    }
  }

  public static TileLayer of(TileLayerKind kind, TileGrid grid) {
    return new TileLayer(defaultName(kind), kind, grid);
  }

  public int width() {
    return grid.getWidth();
  }

  public int height() {
    return grid.getHeight();
  }

  private static String defaultName(TileLayerKind kind) {
    if (kind == null) {
      throw new IllegalArgumentException("Layer kind must not be null");
    }

    String lowerCase = kind.name().toLowerCase(Locale.ROOT);

    return Character.toUpperCase(lowerCase.charAt(0)) + lowerCase.substring(1);
  }
}
