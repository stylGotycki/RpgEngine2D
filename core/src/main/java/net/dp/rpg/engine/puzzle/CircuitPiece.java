package net.dp.rpg.engine.puzzle;

public enum CircuitPiece {
  STRAIGHT(CircuitBoard.NORTH | CircuitBoard.SOUTH),
  CORNER(CircuitBoard.NORTH | CircuitBoard.EAST);

  final int base;

  CircuitPiece(int base) {
    this.base = base;
  }
}
