package net.dp.rpg.game.level;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Array;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.dp.rpg.engine.adaptation.Adaptation;
import net.dp.rpg.engine.adaptation.AdaptiveSession;
import net.dp.rpg.engine.component.*;
import net.dp.rpg.engine.content.ContentSpot;
import net.dp.rpg.engine.content.ContentTags;
import net.dp.rpg.engine.core.Engine;
import net.dp.rpg.engine.core.EngineServices;
import net.dp.rpg.engine.core.Scene;
import net.dp.rpg.engine.core.Script;
import net.dp.rpg.engine.dialogue.Dialogue;
import net.dp.rpg.engine.dialogue.DialogueLibrary;
import net.dp.rpg.engine.floor.archetype.FloorArchetype;
import net.dp.rpg.engine.floor.graph.DoorType;
import net.dp.rpg.engine.floor.type.RoomType;
import net.dp.rpg.engine.physics.TileConverter;
import net.dp.rpg.engine.puzzle.PuzzleSpec;
import net.dp.rpg.engine.tile.room.RoomEdge;
import net.dp.rpg.engine.tile.room.RoomGeometry;
import net.dp.rpg.engine.util.RandomSource;
import net.dp.rpg.game.adaptation.AdaptationOverlay;
import net.dp.rpg.game.adaptation.AdaptationScript;
import net.dp.rpg.game.adaptation.GameSession;
import net.dp.rpg.game.adaptation.MetricsCollector;
import net.dp.rpg.game.dialogue.DialogueController;
import net.dp.rpg.game.dialogue.GameDialogues;
import net.dp.rpg.game.dialogue.NarratorDirector;
import net.dp.rpg.game.enemy.EnemyRegistry;
import net.dp.rpg.game.enemy.GameEnemies;
import net.dp.rpg.game.entity.DefaultEntityProperties;
import net.dp.rpg.game.entity.EnemyEntityCreator;
import net.dp.rpg.game.entity.FixtureCategory;
import net.dp.rpg.game.entity.HatchCreator;
import net.dp.rpg.game.entity.ItemPickupCreator;
import net.dp.rpg.game.entity.NpcCreator;
import net.dp.rpg.game.entity.PlayerCreator;
import net.dp.rpg.game.entity.PowerCoreCreator;
import net.dp.rpg.game.event.EnemyKilledEvent;
import net.dp.rpg.game.event.EnterRoomEvent;
import net.dp.rpg.game.event.GameMessageEvent;
import net.dp.rpg.game.event.InteractEvent;
import net.dp.rpg.game.event.PlayerDeathEvent;
import net.dp.rpg.game.hud.LevelGui;
import net.dp.rpg.game.item.GameItems;
import net.dp.rpg.game.item.ItemDef;
import net.dp.rpg.game.item.LootTable;
import net.dp.rpg.game.item.PlayerStats;
import net.dp.rpg.game.minimap.MinimapWidget;
import net.dp.rpg.game.quest.QuestTexts;
import net.dp.rpg.game.quest.QuestTracker;
import net.dp.rpg.game.script.CameraScript;
import net.dp.rpg.game.script.DoorScript;
import net.dp.rpg.game.script.ItemPickupScript;
import net.dp.rpg.game.script.NpcRole;
import net.dp.rpg.game.script.NpcScript;
import net.dp.rpg.game.script.PlayerScript;
import net.dp.rpg.game.script.PuzzleScript;

public class LevelBuilder {
  public static final String SEED_PROPERTY = "rpg.seed";

  private final long seed;
  private final PlayerStats stats;
  private final GameSession session;
  private final PlayerCarry carry;

  public LevelBuilder(long seed, PlayerStats stats, GameSession session, PlayerCarry carry) {
    this.seed = seed;
    this.stats = stats;
    this.session = session;
    this.carry = carry;
  }

  public LevelBuilder(long seed, PlayerStats stats, GameSession session) {
    this(seed, stats, session, PlayerCarry.NONE);
  }

  public LevelBuilder(long seed) {
    this(seed, PlayerStats.rolled(RandomSource.derive(seed, "player-start")), GameSession.start(seed));
  }

  public static LevelBuilder fromSystemProperty() {
    String value = System.getProperty(SEED_PROPERTY);
    long seed = value == null || value.isBlank() ? new Random().nextLong() : Long.parseLong(value.trim());
    return new LevelBuilder(seed);
  }

  public void build(EngineServices engine, Scene scene) {
    TextureAtlas atlas = engine.getAssetManager().get("atlases/textures.atlas");

    TileConverter tileConverter = new TileConverter();
    FloorArchetype archetype = session.adaptive().archetype();
    Adaptation adaptation = session.adaptive().current();
    TileFloor floor =
        new TileFloor(archetype, adaptation.floor(), adaptation.content(), adaptation.quests(), seed, scene);
    Gdx.app.log("Level", "floor " + session.adaptive().floor() + ", seed " + seed + " (replay with -D" + SEED_PROPERTY
        + "=" + seed + ")");
    adaptation.reasons().forEach(reason -> Gdx.app.log("Adaptation", reason));
    session.beginFloor(seed, new MetricsCollector(floor));
    Engine.eventBus.subscribe(floor, EnterRoomEvent.class);

    int[] playerEntity = {-1};
    DoorManager doorManager = new DoorManager(floor,
        bossRoom -> Gdx.app.postRunnable(() -> openHatch(engine, scene, atlas, floor, bossRoom, playerEntity[0])));
    Engine.eventBus.subscribe(doorManager, EnterRoomEvent.class);
    Engine.eventBus.subscribe(doorManager, EnemyKilledEvent.class);

    for (TileRoom room : floor.getRooms()) {
      BodyDef tileBodyDef = new BodyDef();
      tileBodyDef.type = BodyDef.BodyType.StaticBody;
      tileBodyDef.position.x = room.origin().x() * RoomGeometry.CELL_WIDTH;
      tileBodyDef.position.y = room.origin().y() * RoomGeometry.CELL_HEIGHT;
      Body tileMapBody = scene.getPhysicalWorld().createBody(tileBodyDef);

      Array<FixtureDef> fixtureDefs = tileConverter.creatFixtureDefsOnNotWalkable(room.map(), floor.getTileSystem());

      if (!fixtureDefs.isEmpty()) {
        for (FixtureDef tileFixtureDef : fixtureDefs) {
          tileMapBody.createFixture(tileFixtureDef);
          tileFixtureDef.shape.dispose();
        }
      }

      float fieldSize = 1f;
      Vector2 position = new Vector2();
      for (RoomEdge door : room.doors()) {
        int x = door.doorTileX();
        int y = door.doorTileY();
        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.filter.categoryBits = FixtureCategory.OBSTACLE;
        position.set(x + fieldSize / 2, y + fieldSize / 2);
        PolygonShape shape = new PolygonShape();
        shape.setAsBox(fieldSize / 2, fieldSize / 2);
        fixtureDef.shape = shape;
        int doorId = scene.createEntity();
        scene.createBodyComponent(doorId, tileBodyDef);
        Fixture doorFixture = scene.createFixture(doorId, fixtureDef);

        Vector2 center = new Vector2(worldX(room, x), worldY(room, y));

        scene.getComponent(doorId, TransformComponent.class).setPosition(center);

        String path = "";
        switch (door.direction()) {
          case NORTH -> path = "u";
          case EAST -> path = "r";
          case SOUTH -> path = "d";
          case WEST -> path = "l";
        }
        path = "level/door_" + path;
        Sprite sprite = atlas.createSprite(path);
        if (sprite == null) {
          throw new IllegalStateException("No sprite " + path + " in the atlas");
        }

        sprite.setAlpha(0);
        sprite.setSize(1,1);
        sprite.setOriginCenter();
        sprite.setOriginBasedPosition(center.x, center.y);
        SpriteComponent spriteComponent = new SpriteComponent(sprite, true);
        scene.addComponent(doorId, spriteComponent);

        DoorScript script = new DoorScript(room, door.direction(), doorFixture, room.doorType(door) == DoorType.LOCKED,
            new Vector2(worldX(room, x), worldY(room, y)), floor.roomBehind(room, door), atlas);
        scene.addComponent(doorId, new ScriptComponent(script));
        doorManager.addDoor(room.id(), script);
      }
    }
    doorManager.linkTwins();

    List<PuzzleScript> puzzles = new ArrayList<>();
    BodyDef puzzleBody = new BodyDef();
    puzzleBody.type = BodyDef.BodyType.StaticBody;
    for (TileRoom room : floor.getRooms()) {
      for (PuzzleSpec spec : room.content().puzzles()) {
        PuzzleScript puzzle = new PuzzleScript(spec, room, floor, atlas, solved -> puzzleReward(scene, atlas, solved));
        for (Sprite sprite : puzzle.sprites()) {
          int tile = scene.createEntity();
          puzzleBody.position.set(sprite.getX() + sprite.getOriginX(), sprite.getY() + sprite.getOriginY());
          scene.createBodyComponent(tile, puzzleBody);
          scene.addComponent(tile, new SpriteComponent(sprite, true, true));
        }
        int entity = scene.createEntity();
        scene.addComponent(entity, new ScriptComponent(puzzle));
        Engine.eventBus.subscribe(puzzle, InteractEvent.class);
        puzzles.add(puzzle);
      }
    }

    DialogueController dialogues = new DialogueController();
    DialogueLibrary dialogueLibrary = GameDialogues.library();
    PlayerCreator playerCreator = new PlayerCreator(scene, atlas, stats, dialogues);
    TileRoom start = floor.getStartRoom();
    int[] spawn = floor.walkableTileNear(start, RoomGeometry.CELL_WIDTH / 2, RoomGeometry.CELL_HEIGHT / 2);
    int player = playerCreator.create(worldX(start, spawn[0]), worldY(start, spawn[1]));
    playerEntity[0] = player;
    puzzles.forEach(puzzle -> puzzle.setPlayer(player));
    PowerCoreCreator powerCoreCreator = new PowerCoreCreator(scene, floor);
    floor.getRooms().stream().filter(room -> room.node().type() == RoomType.POWER_FIELD)
        .forEach(room -> powerCoreCreator.create(room, player));
    HealthComponent playerHealth = scene.getComponentStorage(HealthComponent.class).getByEntity(player);
    playerHealth.health = carry.healthFor(playerHealth.maxHealth);

    float cameraHeight = 13;
    int cameraEntity = scene.createEntity();
    OrthographicCamera camera =
        new OrthographicCamera((float) Gdx.graphics.getWidth() / Gdx.graphics.getHeight() * cameraHeight, cameraHeight);
    scene.addComponent(cameraEntity, new CameraComponent(camera));
    BoundingComponent bounds = new BoundingComponent(0, 0, scene.getTileMap().width(), scene.getTileMap().height(),
        camera.viewportWidth, cameraHeight);
    bounds.lerp = 12f;
    bounds.insideTolerance = 1f;
    bounds.useLerp = false;
    bounds.speed = 16;
    scene.addComponent(cameraEntity, bounds);
    scene.setActiveCamera(cameraEntity);
    scene.addComponent(cameraEntity, new FollowComponent(player, 8f));
    CameraScript cameraScript = new CameraScript(player);
    scene.addComponent(cameraEntity, new ScriptComponent(cameraScript));
    Engine.eventBus.subscribe(cameraScript, EnterRoomEvent.class);
    scene.createPointLightComponent(cameraEntity, 64, new Color(0.3f, 0.3f, 0.6f, 1f), camera.viewportWidth, true);

    BodyDef bodyDef = new BodyDef();
    FixtureDef fixtureDef = new FixtureDef();
    PolygonShape polygon = new PolygonShape();
    bodyDef.type = BodyDef.BodyType.DynamicBody;
    int[] boxTile = floor.walkableTileNear(start, spawn[0] + 3, spawn[1]);
    bodyDef.position.x = worldX(start, boxTile[0]);
    bodyDef.position.y = worldY(start, boxTile[1]);
    bodyDef.fixedRotation = false;
    bodyDef.linearDamping = DefaultEntityProperties.LINEAR_DAMPING;
    bodyDef.angularDamping = DefaultEntityProperties.ANGULAR_DAMPING;
    fixtureDef.restitution = 0f;
    fixtureDef.friction = 10f;
    fixtureDef.density = 1f;
    fixtureDef.filter.categoryBits = FixtureCategory.OBSTACLE;
    fixtureDef.isSensor = false;
    fixtureDef.shape = polygon;
    fixtureDef.filter.maskBits = (short) 0xFFFF;

    polygon.setAsBox(0.5f, 0.5f);

    int box1 = scene.createEntity();
    scene.createBodyComponent(box1, bodyDef);
    scene.createFixture(box1, fixtureDef);
    Sprite boxSprite = atlas.createSprite("box");
    boxSprite.setSize(1, 1);
    boxSprite.setOriginCenter();
    SpriteComponent boxSpriteComponent = new SpriteComponent(boxSprite, false);
    scene.addComponent(box1, boxSpriteComponent);

    EnemyEntityCreator enemyCreator = new EnemyEntityCreator(scene, atlas, player, dialogues);
    NpcCreator npcCreator = new NpcCreator(scene, atlas);
    EnemyRegistry enemies = GameEnemies.registry();
    ItemPickupCreator itemCreator = new ItemPickupCreator(scene, atlas);
    LootTable loot = GameItems.loot();
    int maxDepth = floor.getRooms().stream().mapToInt(room -> room.node().depth()).max().orElse(1);
    QuestTracker quests =
        new QuestTracker(floor.getQuests(), floor.getLayout(), new QuestTexts(enemies, GameItems.registry()),
            new LevelQuestHooks(seed, scene, atlas, floor, player, dialogues, enemies, loot, stats));
    QuestTracker.EVENTS.forEach(event -> Engine.eventBus.subscribe(quests, event));

    for (TileRoom room : floor.getRooms()) {
      double depth = maxDepth == 0 ? 0 : (double) room.node().depth() / maxDepth;
      Random itemRandom = RandomSource.derive(seed, "items:" + room.id());
      List<ContentSpot> offers =
          room.content().spots().stream().filter(spot -> spot.tag().equals(ContentTags.SHOP_OFFER)).toList();
      List<ItemDef> offerItems = loot.shopOffers(offers.size(), itemRandom, depth);
      for (int i = 0; i < offers.size(); i++) {
        itemCreator.create(offerItems.get(i), worldX(room, offers.get(i).x()), worldY(room, offers.get(i).y()),
            "shop-" + room.id());
      }

      for (ContentSpot spot : room.content().spots()) {
        float x = worldX(room, spot.x());
        float y = worldY(room, spot.y());
        switch (spot.kind()) {
          case ENEMY -> enemyCreator.create(enemies.get(spot.tag()), x, y, floor, room);
          case ITEM -> {
            if (spot.tag().startsWith(ContentTags.QUEST_ITEM_PREFIX)) {
              ItemDef item = GameItems.registry().get(spot.tag().substring(ContentTags.QUEST_ITEM_PREFIX.length()));
              int entity = itemCreator.create(item, x, y, null, spot.questId());
              if (scriptOf(scene, entity) instanceof ItemPickupScript pickup) {
                quests.registerPickup(pickup);
              }
            } else if (!spot.tag().equals(ContentTags.SHOP_OFFER)) {
              itemCreator.create(loot.resolve(spot.tag(), itemRandom, depth), x, y, null);
            }
          }
          case NPC -> {
            if (spot.tag().startsWith(ContentTags.TALKER_PREFIX)) {
              String dialogueId = spot.tag().substring(ContentTags.TALKER_PREFIX.length());
              NpcScript talker =
                  new NpcScript(NpcRole.TALK, TALKERS.getOrDefault(dialogueId, "Stranger"), dialogueId, spot.questId());
              npcCreator.create(dialogueId.equals("talk.q.sentinel") ? "npc/villager" : "npc/sage", x, y, talker);
              quests.registerTalker(spot.questId(), talker);
            } else {
              NpcScript giver = questGiver(spot, dialogueLibrary);
              npcCreator.create("npc/giver", x, y, giver);
              quests.registerGiver(spot.questId(), giver);
            }
          }
        }
      }
    }
    itemCreator.dispose();

    enemyCreator.dispose();
    npcCreator.dispose();
    playerCreator.dispose();

    polygon.dispose();

    MinimapWidget minimap = new MinimapWidget(floor.getLayout(), atlas, 260, 180);
    Engine.eventBus.subscribe(minimap, EnterRoomEvent.class);
    minimap.setQuestRooms(quests::markedRooms);
    LevelGui levelGui = new LevelGui(engine, scene, player, minimap, stats, atlas, dialogues, quests);

    AdaptationOverlay overlay =
        new AdaptationOverlay(session, atlas, engine.getAssetManager().get("skins/default/default.json", Skin.class));
    Table overlayTable = new Table();
    overlayTable.setFillParent(true);
    overlayTable.left().padLeft(16);
    overlayTable.add(overlay);
    scene.getGui().getStage().addActor(overlayTable);
    AdaptationScript levelScript = new AdaptationScript(session, stats, overlay, player);
    Engine.eventBus.subscribe(levelScript, PlayerDeathEvent.class);
    scene.setSceneScript(levelScript);

    NarratorDirector narrator = new NarratorDirector(floor, dialogues, dialogueLibrary,
        Map.of("boss", GameEnemies.registry().get(ContentTags.BOSS).name()));
    Engine.eventBus.subscribe(narrator, EnterRoomEvent.class);
    narrator.floorStart();

    if (carry.skillPoints() > 0 && scriptOf(scene, player) instanceof PlayerScript playerScript) {
      playerScript.restoreSkillPoints(carry.skillPoints());
    }

    Engine.eventBus.publish(EnterRoomEvent.class, e -> e.room = floor.getActiveRoom());

    scene.setAmbientLight(new Color(0, 0, 0, 0));

    scene.setAttackCategories(FixtureCategory.ENEMY_ATTACK, FixtureCategory.PLAYER_ATTACK);
    scene.setBodyCategories(FixtureCategory.PLAYER, FixtureCategory.ENEMY);
  }

  private void openHatch(EngineServices engine, Scene scene, TextureAtlas atlas, TileFloor floor, TileRoom bossRoom,
      int player) {
    if (engine.getActiveScene() != scene) {
      return;
    }
    int[] block = floor.walkableBlockNear(bossRoom, bossRoom.map().width() / 2 - 1, bossRoom.map().height() / 2 - 1, 2);
    float x = worldX(bossRoom, block[0]) + 0.5f;
    float y = worldY(bossRoom, block[1]) + 0.5f;
    boolean lastFloor = session.adaptive().floor() >= AdaptiveSession.FLOORS;
    new HatchCreator(scene, atlas).create(x, y, player, lastFloor,
        () -> FloorTransition.descend(engine, scene, session, stats, player));
    Engine.eventBus.publish(GameMessageEvent.class,
        e -> e.text = lastFloor ? "The exit is open. Stand on the hatch and press E."
            : "The hatch is open. Stand on it and press E.");
  }

  private NpcScript questGiver(ContentSpot spot, DialogueLibrary library) {
    List<Dialogue> stories = library.withPrefix("giver.story.");
    Dialogue story = stories.get(RandomSource.derive(seed, "giver:" + spot.questId()).nextInt(stories.size()));
    String name = story.node(story.start()).speaker();
    return new NpcScript(NpcRole.QUEST_GIVER, name, story.id(), spot.questId());
  }

  private static final Map<String, String> TALKERS =
      Map.of("talk.q.sentinel", "Sentinel", "talk.q.riddle", "Riddling Sage");

  private void puzzleReward(Scene scene, TextureAtlas atlas, PuzzleScript puzzle) {
    if (puzzle.spec().questId() != null) {
      return;
    }
    PuzzleSpec spec = puzzle.spec();
    Random random = RandomSource.derive(seed, "puzzle-reward:" + puzzle.room().id());
    ItemDef item = GameItems.loot().resolve(ContentTags.LOOT, random, 0.5);
    ItemPickupCreator creator = new ItemPickupCreator(scene, atlas);
    creator.create(item, worldX(puzzle.room(), spec.x() + spec.width() / 2),
        worldY(puzzle.room(), spec.y() + spec.height() / 2), null);
    creator.dispose();
  }

  static Script scriptOf(Scene scene, int entity) {
    ScriptComponent component = scene.getComponentStorage(ScriptComponent.class).getByEntity(entity);
    return component == null ? null : component.script;
  }

  static float worldX(TileRoom room, int tileX) {
    return room.origin().x() * RoomGeometry.CELL_WIDTH + tileX + 0.5f;
  }

  static float worldY(TileRoom room, int tileY) {
    return room.origin().y() * RoomGeometry.CELL_HEIGHT + tileY + 0.5f;
  }
}
