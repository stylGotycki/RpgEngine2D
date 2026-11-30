package net.dp.rpg.engine.puzzle;

public enum PuzzleKind {
  CIRCUIT(7, 3),
  TOGGLE(5, 4),
  SEQUENCE(9, 3);

  private final int width;

  private final int height;

  PuzzleKind(int width, int height) {
    this.width = width;
    this.height = height;
  }

  public int width() {
    return width;
  }

  public int height() {
    return height;
  }
}
