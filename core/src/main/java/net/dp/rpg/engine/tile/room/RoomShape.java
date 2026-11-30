package net.dp.rpg.engine.tile.room;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.stream.Collectors;

public record RoomShape(Set<RoomCell> cells, int cellsAcross, int cellsHigh) {
  public RoomShape {
    if (cells == null || cells.isEmpty()) {
      throw new IllegalArgumentException("Room shape must contain at least one cell");
    }

    cells = Collections.unmodifiableSet(new LinkedHashSet<>(cells));
  }

  public static RoomShape of(Collection<RoomCell> cells) {
    if (cells == null || cells.isEmpty()) {
      throw new IllegalArgumentException("Room shape must contain at least one cell");
    }

    Set<RoomCell> normalised = normalise(cells);

    requireConnected(normalised);

    int across = normalised.stream().mapToInt(RoomCell::x).max().orElseThrow(RoomShape::noCells) + 1;
    int high = normalised.stream().mapToInt(RoomCell::y).max().orElseThrow(RoomShape::noCells) + 1;

    return new RoomShape(normalised, across, high);
  }

  public static RoomShape single() {
    return of(List.of(RoomCell.ORIGIN));
  }

  public static RoomShape parse(String... rows) {
    List<RoomCell> cells = new ArrayList<>();

    for (int row = 0; row < rows.length; row++) {
      String text = rows[row];
      int y = rows.length - 1 - row;

      for (int x = 0; x < text.length(); x++) {
        char symbol = text.charAt(x);

        if (symbol != ' ' && symbol != '.') {
          cells.add(new RoomCell(x, y));
        }
      }
    }

    return of(cells);
  }

  public boolean contains(RoomCell cell) {
    return cells.contains(cell);
  }

  public int size() {
    return cells.size();
  }

  public int tileWidth() {
    return RoomGeometry.tileWidth(cellsAcross);
  }

  public int tileHeight() {
    return RoomGeometry.tileHeight(cellsHigh);
  }

  public RoomCell anchorCell() {
    return cells.stream().min(Comparator.comparingInt(RoomCell::y).thenComparingInt(RoomCell::x))
        .orElseThrow(RoomShape::noCells);
  }

  public List<String> toRows() {
    List<String> rows = new ArrayList<>();

    for (int y = cellsHigh - 1; y >= 0; y--) {
      StringBuilder row = new StringBuilder(cellsAcross);

      for (int x = 0; x < cellsAcross; x++) {
        row.append(contains(new RoomCell(x, y)) ? '#' : '.');
      }

      rows.add(row.toString());
    }

    return rows;
  }

  public List<RoomEdge> outerEdges() {
    return cells
        .stream().flatMap(cell -> Arrays.stream(Direction.values())
            .filter(direction -> !contains(cell.neighbour(direction))).map(direction -> new RoomEdge(cell, direction)))
        .collect(Collectors.toCollection(ArrayList::new));
  }

  private static NoSuchElementException noCells() {
    return new NoSuchElementException("Room shape has no cells");
  }

  private static Set<RoomCell> normalise(Collection<RoomCell> cells) {
    int minX = cells.stream().mapToInt(RoomCell::x).min().orElseThrow(RoomShape::noCells);
    int minY = cells.stream().mapToInt(RoomCell::y).min().orElseThrow(RoomShape::noCells);

    Set<RoomCell> normalised = new LinkedHashSet<>();

    cells.forEach(cell -> normalised.add(new RoomCell(cell.x() - minX, cell.y() - minY)));

    return normalised;
  }

  private static void requireConnected(Set<RoomCell> cells) {
    Deque<RoomCell> pending = new ArrayDeque<>();
    Set<RoomCell> seen = new LinkedHashSet<>();

    RoomCell start = cells.iterator().next();

    pending.add(start);
    seen.add(start);

    while (!pending.isEmpty()) {
      RoomCell current = pending.removeFirst();

      for (Direction direction : Direction.values()) {
        RoomCell neighbour = current.neighbour(direction);

        if (cells.contains(neighbour) && seen.add(neighbour)) {
          pending.addLast(neighbour);
        }
      }
    }

    if (seen.size() != cells.size()) {
      throw new IllegalArgumentException("Room shape is not connected: %d of %d cells are unreachable"
          .formatted(cells.size() - seen.size(), cells.size()));
    }
  }
}
