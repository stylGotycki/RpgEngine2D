package net.dp.rpg.tools.measure;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.dp.rpg.engine.adaptation.FloorSample;
import net.dp.rpg.engine.content.ContentKind;
import net.dp.rpg.engine.content.ContentSpot;
import net.dp.rpg.engine.content.ContentTags;
import net.dp.rpg.engine.content.FloorContent;
import net.dp.rpg.engine.floor.FloorLayout;
import net.dp.rpg.engine.floor.graph.RoomLink;
import net.dp.rpg.engine.floor.graph.RoomNode;
import net.dp.rpg.engine.floor.type.RoomType;
import net.dp.rpg.engine.quest.GoalType;
import net.dp.rpg.engine.quest.Quest;
import net.dp.rpg.engine.quest.QuestWeights;

public final class MapMeasurement {
  private static final List<RoomType> COUNTED_TYPES = List.of(RoomType.NORMAL, RoomType.PUZZLE, RoomType.EMPTY,
      RoomType.COLLECTIBLE, RoomType.POWER_FIELD, RoomType.SHOP, RoomType.MINIBOSS, RoomType.VAULT);

  private MapMeasurement() {
  }

  public static Map<String, Double> of(FloorLayout layout, FloorContent content, List<Quest> quests) {
    FloorSample sample = FloorSample.of(layout, content, quests);
    Map<RoomType, Integer> types = layout.typeCounts();
    Map<String, Double> values = new LinkedHashMap<>();
    double rooms = sample.rooms();

    values.put("rooms", rooms);
    values.put("criticalLength", (double) sample.criticalLength());
    values.put("criticalShare", sample.criticalLength() / rooms);
    values.put("branchRooms", rooms - 1 - sample.criticalLength());
    values.put("longestBranch", (double) longestBranch(layout));
    values.put("deadEnds", (double) sample.deadEnds());
    values.put("loops", (double) sample.loops());
    COUNTED_TYPES.forEach(type -> values.put("rooms" + Names.capitalized(type.name()),
        (double) types.getOrDefault(type, 0)));
    values.put("enemies", (double) sample.enemies());
    values.put("enemiesPerRoom", sample.enemies() / rooms);
    values.put("spiders", count(layout, content, spot -> isEnemy(spot, ContentTags.SPIDER)));
    values.put("skeletons", count(layout, content, spot -> isEnemy(spot, ContentTags.SKELETON)));
    values.put("fightingShare", sample.fightingRooms() / rooms);
    values.put("puzzles", (double) sample.puzzles());
    values.put("potions", (double) sample.potions());
    values.put("healingPotions", (double) sample.healing());
    values.put("items", (double) content.total(ContentKind.ITEM));
    values.put("npcs", (double) content.total(ContentKind.NPC));
    values.put("quests", (double) sample.questCount());
    Arrays.stream(GoalType.values()).filter(type -> QuestWeights.DEFAULTS.of(type) > 0).forEach(
        type -> values.put("quest" + Names.capitalized(type.name()), (double) sample.quests().getOrDefault(type, 0)));
    values.put("questRooms", (double) layout.questRooms());

    return values;
  }

  private static boolean isEnemy(ContentSpot spot, String tag) {
    return spot.kind() == ContentKind.ENEMY && spot.tag().equals(tag);
  }

  private static double count(FloorLayout layout, FloorContent content, Predicate<ContentSpot> filter) {
    return layout.graph().rooms().stream().flatMap(room -> content.of(room).spots().stream()).filter(filter).count();
  }

  private static int longestBranch(FloorLayout layout) {
    Map<RoomNode, Integer> distance = new IdentityHashMap<>();
    Deque<RoomNode> queue = new ArrayDeque<>();

    distance.put(layout.graph().start(), 0);
    queue.add(layout.graph().start());
    layout.criticalPath().forEach(room -> {
      distance.put(room, 0);
      queue.add(room);
    });

    while (!queue.isEmpty()) {
      RoomNode current = queue.poll();

      for (RoomLink link : current.links()) {
        RoomNode next = link.other(current);

        if (!distance.containsKey(next)) {
          distance.put(next, distance.get(current) + 1);
          queue.add(next);
        }
      }
    }

    return distance.values().stream().mapToInt(Integer::intValue).max().orElse(0);
  }
}
