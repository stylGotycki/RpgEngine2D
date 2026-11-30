package net.dp.rpg.engine.floor.io;

import net.dp.rpg.engine.tile.room.RoomCell;

record FloorMirror(int minX, int maxY) {
  static FloorMirror of(FloorDocument document) {
    int minX = Integer.MAX_VALUE;
    int maxY = Integer.MIN_VALUE;

    for (RoomDoc room : document.rooms()) {
      for (RoomCell cell : Cells.read(room.cells())) {
        minX = Math.min(minX, cell.x());
        maxY = Math.max(maxY, cell.y());
      }
    }

    return new FloorMirror(minX, maxY);
  }

  RoomCell apply(RoomCell cell) {
    return new RoomCell(cell.x() - minX, maxY - cell.y());
  }

  static int compareCells(String first, String second) {
    return Cells.ROW_ORDER.compare(Cells.read(first), Cells.read(second));
  }
}
