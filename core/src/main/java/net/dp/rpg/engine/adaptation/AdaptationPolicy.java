package net.dp.rpg.engine.adaptation;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.dp.rpg.engine.content.ContentSettings;
import net.dp.rpg.engine.content.EnemyRange;
import net.dp.rpg.engine.floor.archetype.FloorArchetype;
import net.dp.rpg.engine.floor.settings.BranchSettings;
import net.dp.rpg.engine.floor.settings.FloorSettings;
import net.dp.rpg.engine.floor.settings.LoopSettings;
import net.dp.rpg.engine.floor.settings.RoomMix;
import net.dp.rpg.engine.floor.type.RoomType;
import net.dp.rpg.engine.quest.GoalType;
import net.dp.rpg.engine.quest.QuestWeights;

public final class AdaptationPolicy {
  public static final double DIVERSITY_FLOOR = 0.2;

  public static final double EVERY_ROOM_FIGHTS = 0.3;

  public static final double SIZE_GROWTH_PER_FLOOR = 0.2;

  public static final double DIFFICULTY_GROWTH_PER_FLOOR = 0.1;

  private static final double MAX_PROFILE_SCALE = 2.3;

  public static final double MAX_SIZE_SCALE = 2.8;

  private static final List<RoomType> FIGHTING_ROOMS =
      List.of(RoomType.NORMAL, RoomType.POWER_FIELD, RoomType.VAULT, RoomType.COLLECTIBLE, RoomType.EMPTY);

  public Adaptation adapt(PlayerProfile profile, FloorArchetype archetype) {
    return adapt(profile, archetype, 1);
  }

  public Adaptation adapt(PlayerProfile profile, FloorArchetype archetype, int floorNumber) {
    if (floorNumber < 1) {
      throw new IllegalArgumentException("Floors are numbered from 1, got " + floorNumber);
    }

    double sizeGrowth = 1 + SIZE_GROWTH_PER_FLOOR * (floorNumber - 1);
    double difficultyGrowth = 1 + DIFFICULTY_GROWTH_PER_FLOOR * (floorNumber - 1);
    double c = profile.get(PlayStyle.COMBAT);
    double e = profile.get(PlayStyle.EXPLORATION);
    double k = profile.get(PlayStyle.CAUTION);
    double p = profile.get(PlayStyle.PUZZLES);
    double s = profile.get(PlayStyle.SKILL);
    FloorSettings base = FloorSettings.of(archetype);
    List<String> reasons = new ArrayList<>();

    double profileScale = clamp(Math.pow(2, 0.75 * e + 0.85 * s - 0.45 * pos(c)), 0.45, MAX_PROFILE_SCALE);
    double scale = Math.min(MAX_SIZE_SCALE, profileScale * sizeGrowth);
    int minRooms = Math.max(8, (int) Math.round(base.minRooms() * scale));
    int maxRooms = Math.max(minRooms, (int) Math.round(base.maxRooms() * scale));
    reasons.add(format("Floor %d: size x%.2f, difficulty x%.2f", floorNumber, sizeGrowth, difficultyGrowth));
    reasons.add(format("Size x%.2f: %d-%d rooms", scale, minRooms, maxRooms));

    double linearity = clamp(1.25 * neg(s) + 0.6 * neg(e) - pos(e), 0, 1);
    double open = 1 - linearity;
    double trunk = clamp(lerp(base.trunkRatio() - 0.3 * pos(e), 1, linearity), 0.3, 1);
    double critical = clamp(lerp(base.criticalShare() - 0.25 * pos(e), 1, linearity), 0.2, 1);
    LoopSettings baseLoops = base.loops();
    LoopSettings loops = new LoopSettings(Math.max(0, baseLoops.loopsPerRoom() * (1 + 1.2 * e) * open),
        baseLoops.minCycleRooms(), baseLoops.maxCriticalLoss());
    double chaining = 0.85 * pos(e) * open;
    double noBosses = clamp(1 - 1.5 * pos(p), 0, 1);
    double deadEnds = clamp((e - 0.3) / 0.5, 0, 1) * noBosses;
    String shapeReason =
        "Shape: linearity %.2f, trunk %.2f, critical path %.2f, chained branches %.0f%%, loops %.2f/room";
    reasons.add(format(shapeReason, linearity, trunk, critical, 100 * chaining, loops.loopsPerRoom()));

    RoomMix mix = base.rooms();
    double minibosses = Math.max(0, mix.minibosses() + 1.5 * pos(c) + 0.8 * pos(s) - 0.3 * neg(s)) * noBosses;
    double shops = clamp(mix.shops() + 2.2 * pos(e) + 0.6 * pos(s) - 1.2 * pos(p), 0, 4);
    double normal = mix.normal() * Math.pow(2, 0.8 * c);
    double puzzle = mix.puzzle() * Math.pow(2, 1.8 * p - 1.6 * pos(c));
    double empty = mix.empty() * Math.pow(2, -3 * c);
    double collectible = mix.collectible() * Math.pow(2, 1.2 * e - 1.5 * pos(s));
    RoomMix rooms = mix.withShops(shops).withMinibosses(minibosses).withFillers(normal, puzzle, empty, collectible);
    reasons.add(format(
        "Rooms: shops %.1f, minibosses %.1f + %.0f%% of dead ends, " + "puzzles x%.2f, empty x%.2f, treasure x%.2f",
        shops, minibosses, 100 * deadEnds, puzzle / mix.puzzle(), empty / mix.empty(),
        collectible / mix.collectible()));

    double questRatio =
        clamp(base.questRoomRatio() * Math.pow(2, 1.1 * e + 0.5 * pos(p) - 5 * pos(c - 0.3) - neg(s)), 0, 0.7);
    int bundleMax = (int) clamp(Math.round(base.questBundleMax() + 3.5 * Math.min(0, s)), 1, base.questBundleMax());

    FloorSettings floor = base.withRooms(minRooms, maxRooms).withTrunkRatio(trunk).withCriticalShare(critical)
        .withLoops(loops).withQuestRoomRatio(questRatio).withQuestBundleMax(bundleMax).withLinearity(linearity)
        .withBranches(new BranchSettings(chaining, deadEnds)).withRoomMix(rooms);

    ContentSettings defaults = ContentSettings.DEFAULTS;
    double difficulty = clamp(1 + 0.45 * s + 0.35 * c - 0.35 * pos(e), 0.35, 1.9) * difficultyGrowth;
    double potions = clamp(defaults.potionChance() * Math.pow(2, 1.2 * c - 1.1 * s + 0.5 * k), 0.02, 0.6);
    double healing = clamp(0.6 * pos(c) + 0.4 * neg(s), 0, 0.8);
    ContentSettings content = defaults.withDifficulty(difficulty).withPotionChance(potions).withHealingShare(healing);
    if (c >= EVERY_ROOM_FIGHTS) {
      content = content.withEnemies(everyRoomFights(defaults.enemies()));
    }
    String everyRoomReason = c >= EVERY_ROOM_FIGHTS ? ", an enemy in every combat room" : "";
    reasons.add(format("Enemies: difficulty x%.2f%s", difficulty, everyRoomReason));
    reasons.add(
        format("Potions: %.0f%% of rooms, %.0f%% of them healing, plus random drops", potions * 100, healing * 100));

    QuestWeights quests = questWeights(c, e, p, s);
    reasons.add(format("Quests: %.0f%% of free rooms, up to %d rooms per quest; %s", questRatio * 100, bundleMax,
        describe(quests)));

    return new Adaptation(profile, floor, content, quests, reasons);
  }

  private static Map<RoomType, EnemyRange> everyRoomFights(Map<RoomType, EnemyRange> enemies) {
    Map<RoomType, EnemyRange> result = new EnumMap<>(RoomType.class);
    result.putAll(enemies);

    for (RoomType type : FIGHTING_ROOMS) {
      EnemyRange range = enemies.getOrDefault(type, new EnemyRange(0, 0));
      int min = Math.max(1, range.min());
      result.put(type, new EnemyRange(min, Math.max(min + 1, range.max())));
    }

    return result;
  }

  private static QuestWeights questWeights(double combat, double exploration, double puzzles, double skill) {
    QuestWeights defaults = QuestWeights.DEFAULTS;
    Map<GoalType, Double> weights = new EnumMap<>(GoalType.class);

    weights.put(GoalType.KILL, defaults.of(GoalType.KILL) + 0.8 * combat);
    weights.put(GoalType.CHALLENGE, defaults.of(GoalType.CHALLENGE) + 0.6 * combat + 0.2 * skill);
    weights.put(GoalType.REACH, defaults.of(GoalType.REACH) + 0.6 * exploration);
    weights.put(GoalType.PUZZLE, defaults.of(GoalType.PUZZLE) + 1.0 * puzzles);
    weights.put(GoalType.TALK, defaults.of(GoalType.TALK) + 0.6 * puzzles);
    weights.put(GoalType.COLLECT, defaults.of(GoalType.COLLECT));
    weights.replaceAll((type, weight) -> Math.max(0, weight));

    double highest = weights.values().stream().mapToDouble(Double::doubleValue).max().orElse(1);
    weights.replaceAll((type, weight) -> defaults.of(type) <= 0 ? 0 : Math.max(weight, DIVERSITY_FLOOR * highest));

    return new QuestWeights(weights);
  }

  private static String describe(QuestWeights quests) {
    double total = quests.weights().values().stream().mapToDouble(Double::doubleValue).sum();
    StringBuilder text = new StringBuilder();

    for (GoalType type : GoalType.values()) {
      if (quests.of(type) > 0) {
        text.append(text.isEmpty() ? "" : ", ").append(type).append(' ')
            .append(Math.round(100 * quests.of(type) / total)).append('%');
      }
    }

    return text.toString();
  }

  private static String format(String pattern, Object... values) {
    return String.format(Locale.ROOT, pattern, values);
  }

  private static double pos(double value) {
    return Math.max(0, value);
  }

  private static double neg(double value) {
    return Math.max(0, -value);
  }

  private static double lerp(double from, double to, double amount) {
    return from + (to - from) * amount;
  }

  private static double clamp(double value, double min, double max) {
    return Math.max(min, Math.min(max, value));
  }
}
