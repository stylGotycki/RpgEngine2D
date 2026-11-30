package net.dp.rpg.engine.interior;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.dp.rpg.engine.floor.RoomBlueprint;
import net.dp.rpg.engine.floor.type.RoomType;
import net.dp.rpg.engine.interior.corpus.Zone;
import net.dp.rpg.engine.interior.model.InteriorModel;
import net.dp.rpg.engine.interior.model.TileClasses;
import net.dp.rpg.engine.interior.pass.RoomCanvas;
import net.dp.rpg.engine.tile.TileGrid;
import net.dp.rpg.engine.tile.TileLayer;
import net.dp.rpg.engine.tile.TileLayerKind;
import net.dp.rpg.engine.tile.TileMapData;
import net.dp.rpg.engine.tile.room.Direction;
import net.dp.rpg.engine.wfc.WeightTable;

final class EmergencyRoom {
  private EmergencyRoom() {
  }

  static TileMapData build(RoomCanvas canvas, InteriorContext context, Random skinRandom) {
    RoomBlueprint blueprint = canvas.blueprint();
    TileClasses classes = context.classes();
    int floor = heaviest(context.model(), Zone.INTERIOR);
    Map<Integer, Integer> doorTokens = doorTokens(canvas, context);
    Map<Integer, Integer> wallTokens = wallTokens(canvas, context, floor);
    TileGrid ground = new TileGrid(canvas.width(), canvas.height());
    TileGrid details = new TileGrid(canvas.width(), canvas.height());

    for (int y = 0; y < canvas.height(); y++) {
      for (int x = 0; x < canvas.width(); x++) {
        Zone zone = canvas.zones().zoneAt(x, y);

        if (zone == Zone.VOID) {
          continue;
        }

        int token = switch (zone) {
          case WALL -> wallTokens.get(x + y * canvas.width());
          case DOOR -> doorTokens.get(x + y * canvas.width());
          default -> floor;
        };

        ground.set(x, y, classes.skinOf(token, skinRandom));
      }
    }

    List<TileLayer> layers = List.of(new TileLayer("Ground", TileLayerKind.GROUND, ground),
        new TileLayer("Details", TileLayerKind.DETAILS, details));

    return new TileMapData(layers, canvas.objects(), canvas.mapProperties());
  }

  private static Map<Integer, Integer> doorTokens(RoomCanvas canvas, InteriorContext context) {
    Map<Integer, Integer> tokens = new HashMap<>();

    canvas.blueprint().doors().forEach((edge, doorType) -> tokens
        .put(edge.doorTileX() + edge.doorTileY() * canvas.width(),
            context.doors().tokenOf(doorType, edge.direction())));

    return tokens;
  }

  private static Map<Integer, Integer> wallTokens(RoomCanvas canvas, InteriorContext context, int floor) {
    InteriorModel model = context.model();
    WeightTable table = model.weightsOf(RoomType.NORMAL, Zone.WALL);
    int fallback = heaviest(model, Zone.WALL);
    Map<Integer, Integer> tokens = new HashMap<>();

    for (int y = 0; y < canvas.height(); y++) {
      for (int x = 0; x < canvas.width(); x++) {
        if (canvas.zones().zoneAt(x, y) == Zone.WALL) {
          tokens.put(x + y * canvas.width(), bestWall(canvas, model, table, floor, x, y, fallback));
        }
      }
    }

    return tokens;
  }

  private static int bestWall(RoomCanvas canvas, InteriorModel model, WeightTable table, int floor, int x, int y,
      int fallback) {
    int best = fallback;
    double bestWeight = 0.0;

    for (int token = 0; token < table.tokenCount(); token++) {
      if (table.weight(token) > bestWeight && fitsNeighbours(canvas, model, floor, token, x, y)) {
        best = token;
        bestWeight = table.weight(token);
      }
    }

    return best;
  }

  private static boolean fitsNeighbours(RoomCanvas canvas, InteriorModel model, int floor, int token, int x, int y) {
    for (Direction direction : Direction.values()) {
      int neighbourX = x + direction.getDeltaX();
      int neighbourY = y + direction.getDeltaY();
      Zone zone = canvas.zones().isInside(neighbourX, neighbourY) ? canvas.zones().zoneAt(neighbourX, neighbourY)
          : Zone.VOID;
      int neighbour = switch (zone) {
        case VOID -> TileClasses.VOID;
        case INTERIOR -> floor;
        default -> -1;
      };

      if (neighbour >= 0 && !model.rules().allows(token, direction, neighbour)) {
        return false;
      }
    }

    return true;
  }

  private static int heaviest(InteriorModel model, Zone zone) {
    WeightTable table = model.weightsOf(RoomType.NORMAL, zone);
    int best = -1;
    double bestWeight = 0.0;

    for (int token = 0; token < table.tokenCount(); token++) {
      if (table.weight(token) > bestWeight) {
        bestWeight = table.weight(token);
        best = token;
      }
    }

    return best;
  }
}
