package net.dp.rpg.engine.interior.prefab;

import java.util.List;
import net.dp.rpg.engine.interior.corpus.CorpusScanner;
import net.dp.rpg.engine.tile.TileMapObject;

public record PrefabPlacement(Prefab prefab, PrefabOrientation orientation, int originX, int originY) {
  public List<TileMapObject> accessPoints() {
    return orientation.objects().stream().filter(object -> object.isType(CorpusScanner.ACCESS_TYPE))
        .map(object -> new TileMapObject(object.id(), object.name(), object.type(), object.x() + originX,
            object.y() + originY, object.width(), object.height(), object.properties()))
        .toList();
  }
}
