package net.dp.rpg.tools.measure;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.dp.rpg.engine.adaptation.Adaptation;
import net.dp.rpg.engine.content.ContentGenerator;
import net.dp.rpg.engine.content.FloorContent;
import net.dp.rpg.engine.floor.FloorGenerator;
import net.dp.rpg.engine.floor.FloorLayout;
import net.dp.rpg.engine.floor.archetype.FloorArchetype;
import net.dp.rpg.engine.floor.graph.RoomNode;
import net.dp.rpg.engine.interior.GeneratedRoom;
import net.dp.rpg.engine.interior.InteriorContext;
import net.dp.rpg.engine.interior.InteriorGenerator;
import net.dp.rpg.engine.quest.Quest;
import net.dp.rpg.engine.quest.QuestContent;
import net.dp.rpg.engine.quest.QuestPlanner;
import net.dp.rpg.engine.tile.TileSystem;
import net.dp.rpg.game.level.PlaceholderInterior;

public final class MapPipeline implements AutoCloseable {
  private final FloorGenerator floors = new FloorGenerator();

  private final TileSystem tiles;

  private final InteriorGenerator interiors;

  private final double tilesetMillis;

  private final double corpusMillis;

  public record Generated(FloorLayout layout, FloorContent content, List<Quest> quests, StageTimes times) {
  }

  public MapPipeline() {
    long started = System.nanoTime();
    this.tiles = new TileSystem(1L);
    tiles.loadTileset(PlaceholderInterior.TILESET);
    long tilesetLoaded = System.nanoTime();
    InteriorContext context = PlaceholderInterior.load(tiles);
    this.interiors = PlaceholderInterior.generator(context, tiles);
    long corpusLoaded = System.nanoTime();

    this.tilesetMillis = (tilesetLoaded - started) / 1e6;
    this.corpusMillis = (corpusLoaded - tilesetLoaded) / 1e6;
  }

  public double tilesetMillis() {
    return tilesetMillis;
  }

  public double corpusMillis() {
    return corpusMillis;
  }

  public Generated generate(FloorArchetype archetype, Adaptation adaptation, long seed) {
    long started = System.nanoTime();
    FloorLayout layout = floors.generate(archetype, adaptation.floor(), seed);
    long layoutDone = System.nanoTime();

    Map<RoomNode, GeneratedRoom> generated = new IdentityHashMap<>();
    List<Double> roomMillis = new ArrayList<>();

    for (RoomNode node : layout.graph().rooms()) {
      long roomStarted = System.nanoTime();
      generated.putIfAbsent(node, interiors.generate(layout.blueprintOf(node)));
      roomMillis.add((System.nanoTime() - roomStarted) / 1e6);
    }

    long interiorsDone = System.nanoTime();
    List<Quest> planned = new QuestPlanner(adaptation.quests()).plan(layout);
    long questsDone = System.nanoTime();
    FloorContent content = new ContentGenerator(tiles.types(), adaptation.content()).generate(layout, generated::get,
        planned);
    List<Quest> quests = QuestContent.reconcile(planned, layout, content);
    long contentDone = System.nanoTime();

    StageTimes times = new StageTimes((layoutDone - started) / 1e6, (interiorsDone - layoutDone) / 1e6,
        (questsDone - interiorsDone) / 1e6, (contentDone - questsDone) / 1e6, roomMillis);

    return new Generated(layout, content, quests, times);
  }

  public Map<String, Double> measure(FloorArchetype archetype, Adaptation adaptation, long seed) {
    Generated floor = generate(archetype, adaptation, seed);

    Map<String, Double> values = new LinkedHashMap<>();
    values.put("attempt", (double) floor.layout().descriptor().attempt());
    values.put("millis", floor.times().totalMillis());
    values.putAll(MapMeasurement.of(floor.layout(), floor.content(), floor.quests()));
    return values;
  }

  @Override
  public void close() {
    tiles.dispose();
  }
}
