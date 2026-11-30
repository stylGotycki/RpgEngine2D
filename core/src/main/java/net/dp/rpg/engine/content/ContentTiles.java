package net.dp.rpg.engine.content;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import net.dp.rpg.engine.interior.GeneratedRoom;
import net.dp.rpg.engine.interior.pass.RoomReachability;
import net.dp.rpg.engine.tile.TileGrid;
import net.dp.rpg.engine.tile.TileLayerKind;
import net.dp.rpg.engine.tile.TileMapData;
import net.dp.rpg.engine.tile.TileRole;
import net.dp.rpg.engine.tile.TileTypeRegistry;
import net.dp.rpg.engine.tile.room.RoomEdge;

final class ContentTiles {
  private final TileTypeRegistry types;

  private final RoomReachability reachability;

  private final TileMapData map;

  private final List<int[]> doors = new ArrayList<>();

  private final List<int[]> floor = new ArrayList<>();

  private final Set<Integer> blocked = new HashSet<>();

  ContentTiles(GeneratedRoom generated, TileTypeRegistry types, RoomReachability reachability) {
    this.types = types;
    this.reachability = reachability;
    this.map = generated.map();

    for (RoomEdge door : generated.blueprint().doors().keySet()) {
      doors.add(new int[] {door.doorTileX(), door.doorTileY()});
    }

    for (int y = 0; y < map.height(); y++) {
      for (int x = 0; x < map.width(); x++) {
        int[] tile = {x, y};

        if (isPlainFloor(x, y) && doorDistance(tile) > 0) {
          floor.add(tile);
        }
      }
    }
  }

  List<int[]> floor(int clearance, Random random) {
    List<int[]> pool = new ArrayList<>();

    for (int[] tile : floor) {
      if (doorDistance(tile) >= clearance && !blocked.contains(key(tile[0], tile[1]))) {
        pool.add(tile);
      }
    }

    Collections.shuffle(pool, random);

    return pool;
  }

  boolean isFloor(int[] tile) {
    return tile[0] >= 0 && tile[1] >= 0 && tile[0] < map.width() && tile[1] < map.height()
        && isPlainFloor(tile[0], tile[1]) && doorDistance(tile) > 0 && !blocked.contains(key(tile[0], tile[1]));
  }

  private int key(int x, int y) {
    return y * map.width() + x;
  }

  void block(int x, int y, int width, int height) {
    for (int dy = 0; dy < height; dy++) {
      for (int dx = 0; dx < width; dx++) {
        blocked.add(key(x + dx, y + dy));
      }
    }
  }

  int[] area(int width, int height) {
    double centerX = floor.stream().mapToInt(tile -> tile[0]).average().orElse(0);
    double centerY = floor.stream().mapToInt(tile -> tile[1]).average().orElse(0);
    int[] best = null;
    double bestDistance = Double.MAX_VALUE;

    for (int y = 0; y + height <= map.height(); y++) {
      for (int x = 0; x + width <= map.width(); x++) {
        double distance = Math.hypot(x + width / 2.0 - centerX, y + height / 2.0 - centerY);

        if (distance < bestDistance && fits(x, y, width, height)) {
          best = new int[] {x, y};
          bestDistance = distance;
        }
      }
    }

    return best;
  }

  private boolean fits(int x, int y, int width, int height) {
    for (int dy = 0; dy < height; dy++) {
      for (int dx = 0; dx < width; dx++) {
        int[] tile = {x + dx, y + dy};

        if (!isFloor(tile) || doorDistance(tile) < 2) {
          return false;
        }
      }
    }

    return true;
  }

  int doorDistance(int[] tile) {
    return ContentGenerator.distance(tile, doors);
  }

  boolean cutsOff(int[] blocked) {
    return reachable(null) - 1 != reachable(blocked);
  }

  private int reachable(int[] blocked) {
    if (doors.isEmpty()) {
      return 0;
    }

    boolean[] seen = new boolean[map.width() * map.height()];
    Deque<int[]> pending = new ArrayDeque<>();
    int count = 0;

    for (int[] door : doors) {
      if (!seen[door[1] * map.width() + door[0]]) {
        seen[door[1] * map.width() + door[0]] = true;
        pending.add(door);
      }
    }

    while (!pending.isEmpty()) {
      int[] tile = pending.poll();
      count++;

      for (int[] step : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
        int x = tile[0] + step[0];
        int y = tile[1] + step[1];

        if (x < 0 || y < 0 || x >= map.width() || y >= map.height() || seen[y * map.width() + x]
            || (blocked != null && blocked[0] == x && blocked[1] == y) || !reachability.isWalkable(map, x, y)) {
          continue;
        }

        seen[y * map.width() + x] = true;
        pending.add(new int[] {x, y});
      }
    }

    return count;
  }

  private boolean isPlainFloor(int x, int y) {
    int ground = map.requireLayer(TileLayerKind.GROUND).grid().getOrEmpty(x, y);

    if (ground == TileGrid.EMPTY || types.require(ground).role() != TileRole.FLOOR) {
      return false;
    }

    int detail =
        map.findLayer(TileLayerKind.DETAILS).map(layer -> layer.grid().getOrEmpty(x, y)).orElse(TileGrid.EMPTY);

    return detail == TileGrid.EMPTY && reachability.isWalkable(map, x, y);
  }
}
