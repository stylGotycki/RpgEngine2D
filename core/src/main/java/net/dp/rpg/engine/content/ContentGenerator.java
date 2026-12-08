package net.dp.rpg.engine.content;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.dp.rpg.engine.floor.FloorLayout;
import net.dp.rpg.engine.floor.QuestBundle;
import net.dp.rpg.engine.floor.graph.RoomNode;
import net.dp.rpg.engine.floor.type.RoomType;
import net.dp.rpg.engine.interior.GeneratedRoom;
import net.dp.rpg.engine.interior.pass.RoomReachability;
import net.dp.rpg.engine.puzzle.PuzzleKind;
import net.dp.rpg.engine.puzzle.PuzzleSpec;
import net.dp.rpg.engine.quest.PuzzleRequest;
import net.dp.rpg.engine.quest.Quest;
import net.dp.rpg.engine.quest.QuestContent;
import net.dp.rpg.engine.tile.TileTypeRegistry;
import net.dp.rpg.engine.tile.room.RoomEdge;
import net.dp.rpg.engine.util.RandomSource;

public final class ContentGenerator {
  private static final Set<RoomType> NO_KEY_ROOMS =
      EnumSet.of(RoomType.START, RoomType.BOSS, RoomType.SHOP, RoomType.VAULT);

  private final TileTypeRegistry types;

  private final RoomReachability reachability;

  private final ContentSettings settings;

  public ContentGenerator(TileTypeRegistry types, ContentSettings settings) {
    this.types = types;
    this.reachability = new RoomReachability(types);
    this.settings = settings;
  }

  public FloorContent generate(FloorLayout layout, Function<RoomNode, GeneratedRoom> interiors) {
    return generate(layout, interiors, List.of());
  }

  public FloorContent generate(FloorLayout layout, Function<RoomNode, GeneratedRoom> interiors, List<Quest> quests) {
    int maxDepth = layout.graph().rooms().stream().mapToInt(RoomNode::depth).max().orElse(0);
    Map<RoomNode, Integer> keys = vaultKeys(layout);
    Map<RoomNode, RoomContent> rooms = layout.graph().rooms().stream()
        .collect(Collectors.toMap(room -> room,
            room -> place(layout, room, interiors.apply(room), maxDepth, quests, keys.getOrDefault(room, 0)),
            (first, second) -> first, IdentityHashMap::new));

    return new FloorContent(rooms);
  }

  static Map<RoomNode, Integer> vaultKeys(FloorLayout layout) {
    List<RoomNode> rooms = layout.graph().rooms();
    List<RoomNode> holders = rooms.stream().filter(room -> !NO_KEY_ROOMS.contains(room.type())).toList();
    List<RoomNode> pool =
        holders.isEmpty() ? rooms.stream().filter(room -> room.type() != RoomType.VAULT).toList() : holders;
    Map<RoomNode, Integer> keys = new IdentityHashMap<>();

    if (pool.isEmpty()) {
      return keys;
    }

    rooms.stream().filter(room -> room.type() == RoomType.VAULT).forEach(vault -> {
      Random random = RandomSource.derive(layout.seed(), "vault-key:" + vault.index());
      keys.merge(pool.get(random.nextInt(pool.size())), 1, Integer::sum);
    });

    return keys;
  }

  RoomContent place(FloorLayout layout, RoomNode room, GeneratedRoom generated, int maxDepth, List<Quest> quests,
      int keys) {
    Random random = RandomSource.derive(layout.seed(), "content:" + room.index());
    ContentTiles tiles = new ContentTiles(generated, types, reachability);
    List<ContentSpot> spots = new ArrayList<>();
    double depth = maxDepth == 0 ? 0 : (double) room.depth() / maxDepth;
    QuestBundle quest = layout.questOf(room);
    boolean questGiver = quest != null && quest.entrance() == room;

    List<PuzzleSpec> puzzles = new ArrayList<>();
    Random puzzleRandom = RandomSource.derive(layout.seed(), "puzzle:" + room.index());

    List<PuzzleRequest> questPuzzles = QuestContent.puzzles(quests, room.index());
    PuzzleKind ownKind = PuzzleKind.values()[puzzleRandom.nextInt(PuzzleKind.values().length)];

    questPuzzles.forEach(request -> placePuzzle(tiles, request.kind(), request.questId(), puzzleRandom, puzzles));
    if (room.type() == RoomType.PUZZLE && questPuzzles.isEmpty()) {
      placePuzzle(tiles, ownKind, null, puzzleRandom, puzzles);
    }

    if (questGiver) {
      placeQuestGiver(tiles, entryDoors(layout, room, generated), quest.id(), random, spots);
    }

    QuestContent.talkers(quests, room.index())
        .forEach(talker -> placeNpc(tiles, tiles.floor(settings.npcDoorClearance(), random),
            ContentTags.talker(talker.dialogueId()), talker.questId(), spots));

    placeItems(room, quest != null, tiles, random, spots);

    QuestContent.items(quests, room.index()).forEach(item -> place(ContentKind.ITEM,
        ContentTags.questItem(item.itemId()), item.questId(), tiles.floor(2, random), spots));

    if (!questGiver) {
      placeEnemies(room.type(), depth, tiles, random, spots, QuestContent.enemies(quests, room.index()));
    }

    placeKeys(keys, tiles, RandomSource.derive(layout.seed(), "vault-key-spot:" + room.index()), spots);

    return new RoomContent(spots, puzzles);
  }

  private void placeKeys(int keys, ContentTiles tiles, Random random, List<ContentSpot> spots) {
    for (int i = 0; i < keys; i++) {
      List<int[]> pool = tiles.floor(2, random);

      place(ContentKind.ITEM, ContentTags.VAULT_KEY, pool.isEmpty() ? tiles.floor(1, random) : pool, spots);
    }
  }

  private void placePuzzle(ContentTiles tiles, PuzzleKind kind, String questId, Random random,
      List<PuzzleSpec> puzzles) {
    long seed = random.nextLong();
    List<PuzzleKind> kinds = new ArrayList<>(List.of(kind));

    Arrays.stream(PuzzleKind.values()).filter(other -> other != kind)
        .sorted(Comparator.comparingInt(other -> other.width() * other.height())).forEach(kinds::add);

    for (PuzzleKind candidate : kinds) {
      int[] corner = tiles.area(candidate.width(), candidate.height());

      if (corner != null) {
        puzzles.add(new PuzzleSpec(candidate, corner[0], corner[1], seed, questId));
        tiles.block(corner[0] - 1, corner[1] - 1, candidate.width() + 2, candidate.height() + 2);
        return;
      }
    }
  }

  private void placeQuestGiver(ContentTiles tiles, List<int[]> entries, String questId, Random random,
      List<ContentSpot> spots) {
    int target = settings.npcDoorClearance() + 1;
    List<int[]> pool = tiles.floor(settings.npcDoorClearance(), random);

    pool.sort(Comparator.comparingInt(tile -> Math.abs(distance(tile, entries) - target)));
    placeNpc(tiles, pool, ContentTags.QUEST_GIVER, questId, spots);
  }

  private void placeNpc(ContentTiles tiles, List<int[]> pool, String tag, String questId, List<ContentSpot> spots) {
    for (int[] tile : pool) {
      if (!tiles.cutsOff(tile) && farFromAll(tile, spots, 1)) {
        spots.add(new ContentSpot(ContentKind.NPC, tag, questId, tile[0], tile[1]));
        return;
      }
    }
  }

  private static List<int[]> entryDoors(FloorLayout layout, RoomNode room, GeneratedRoom generated) {
    List<int[]> entries = new ArrayList<>();
    List<int[]> all = new ArrayList<>();

    for (RoomEdge door : generated.blueprint().doors().keySet()) {
      int[] tile = {door.doorTileX(), door.doorTileY()};
      RoomNode behind = layout.graph().roomAt(room.toFloorCell(door.cell()).neighbour(door.direction()));

      all.add(tile);
      if (behind != null && behind.depth() < room.depth()) {
        entries.add(tile);
      }
    }

    return entries.isEmpty() ? all : entries;
  }

  static int distance(int[] tile, List<int[]> targets) {
    int best = Integer.MAX_VALUE;

    for (int[] target : targets) {
      best = Math.min(best, Math.max(Math.abs(target[0] - tile[0]), Math.abs(target[1] - tile[1])));
    }

    return best;
  }

  private void placeItems(RoomNode room, boolean inQuest, ContentTiles tiles, Random random, List<ContentSpot> spots) {
    switch (room.type()) {
      case SHOP -> placeShop(tiles, random, spots);
      case VAULT -> placeFar(ContentKind.ITEM, ContentTags.EQUIPMENT, tiles, random, spots);
      case COLLECTIBLE -> placeFar(ContentKind.ITEM, ContentTags.LOOT, tiles, random, spots);
      case NORMAL, EMPTY -> {
        boolean potion = random.nextDouble() < settings.potionChance();

        if (potion && !inQuest) {
          boolean healing = settings.healingShare() > 0 && random.nextDouble() < settings.healingShare();
          place(ContentKind.ITEM, healing ? ContentTags.HEALING_POTION : ContentTags.POTION, tiles.floor(2, random),
              spots);
        }
      }
      default -> {
      }
    }
  }

  private void placeShop(ContentTiles tiles, Random random, List<ContentSpot> spots) {
    int count = settings.shopOffers();
    List<int[]> pool = tiles.floor(2, random);
    double centerX = pool.stream().mapToInt(tile -> tile[0]).average().orElse(0);
    double centerY = pool.stream().mapToInt(tile -> tile[1]).average().orElse(0);

    pool.sort(Comparator.comparingDouble(tile -> Math.hypot(tile[0] - centerX, tile[1] - centerY)));

    for (int[] middle : pool) {
      List<int[]> row = new ArrayList<>();

      for (int i = 0; i < count; i++) {
        int[] tile = {middle[0] + 2 * (i - count / 2), middle[1]};

        if (tiles.isFloor(tile) && tiles.doorDistance(tile) >= 2) {
          row.add(tile);
        }
      }

      if (row.size() == count) {
        row.forEach(tile -> spots.add(ContentSpot.of(ContentKind.ITEM, ContentTags.SHOP_OFFER, tile[0], tile[1])));
        return;
      }
    }

    for (int i = 0; i < count; i++) {
      place(ContentKind.ITEM, ContentTags.SHOP_OFFER, pool, spots);
    }
  }

  private void placeFar(ContentKind kind, String tag, ContentTiles tiles, Random random, List<ContentSpot> spots) {
    List<int[]> pool = tiles.floor(2, random);

    pool.sort(Comparator.comparingInt((int[] tile) -> tiles.doorDistance(tile)).reversed());
    place(kind, tag, pool, spots);
  }

  private void placeEnemies(RoomType type, double depth, ContentTiles tiles, Random random, List<ContentSpot> spots,
      Map<String, Integer> questNeeds) {
    EnemyRange range = settings.enemiesOf(type);
    double base = range.min() + random.nextInt(range.max() - range.min() + 1);

    if (type == RoomType.NORMAL) {
      base += settings.depthBonus() * depth;
    }

    int count = (int) Math.round(base * settings.difficulty());
    List<int[]> pool = tiles.floor(settings.enemyDoorClearance(), random);

    if (type == RoomType.BOSS || type == RoomType.MINIBOSS) {
      List<int[]> far = new ArrayList<>(pool);

      far.sort(Comparator.comparingInt((int[] tile) -> tiles.doorDistance(tile)).reversed());
      place(ContentKind.ENEMY, type == RoomType.BOSS ? ContentTags.BOSS : ContentTags.MINIBOSS, far, spots);
    }

    for (int i = 0; i < count; i++) {
      place(ContentKind.ENEMY, enemyType(depth, random), pool, spots);
    }

    questNeeds.forEach((tag, needed) -> {
      long present = spots.stream().filter(spot -> spot.kind() == ContentKind.ENEMY && spot.tag().equals(tag)).count();

      for (long i = present; i < needed; i++) {
        place(ContentKind.ENEMY, tag, pool, spots);
      }
    });
  }

  private String enemyType(double depth, Random random) {
    double total = settings.enemyTypes().stream().mapToDouble(type -> type.at(depth)).sum();
    double roll = random.nextDouble() * total;

    for (EnemyWeight type : settings.enemyTypes()) {
      roll -= type.at(depth);

      if (roll < 0) {
        return type.tag();
      }
    }

    return settings.enemyTypes().get(settings.enemyTypes().size() - 1).tag();
  }

  private void place(ContentKind kind, String tag, List<int[]> pool, List<ContentSpot> spots) {
    place(kind, tag, null, pool, spots);
  }

  private void place(ContentKind kind, String tag, String questId, List<int[]> pool, List<ContentSpot> spots) {
    for (int spacing = settings.spacing(); spacing >= 1; spacing--) {
      for (int[] tile : pool) {
        if (farFromAll(tile, spots, spacing)) {
          spots.add(new ContentSpot(kind, tag, questId, tile[0], tile[1]));
          return;
        }
      }
    }
  }

  private static boolean farFromAll(int[] tile, List<ContentSpot> spots, int spacing) {
    return spots.stream()
        .noneMatch(spot -> Math.max(Math.abs(spot.x() - tile[0]), Math.abs(spot.y() - tile[1])) < spacing);
  }

}
