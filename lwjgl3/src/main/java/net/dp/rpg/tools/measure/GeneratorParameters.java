package net.dp.rpg.tools.measure;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import net.dp.rpg.engine.adaptation.Adaptation;
import net.dp.rpg.engine.content.ContentSettings;
import net.dp.rpg.engine.floor.settings.FloorSettings;
import net.dp.rpg.engine.floor.settings.RoomMix;
import net.dp.rpg.engine.floor.type.RoomType;
import net.dp.rpg.engine.quest.GoalType;
import net.dp.rpg.engine.quest.QuestWeights;

public final class GeneratorParameters {
  private GeneratorParameters() {
  }

  public static Map<String, Double> of(Adaptation adaptation) {
    Map<String, Double> values = new LinkedHashMap<>();
    FloorSettings floor = adaptation.floor();
    RoomMix rooms = floor.rooms();
    ContentSettings content = adaptation.content();
    double fillers = rooms.normal() + rooms.puzzle() + rooms.empty() + rooms.collectible();

    values.put("minRooms", (double) floor.minRooms());
    values.put("maxRooms", (double) floor.maxRooms());
    values.put("linearity", floor.linearity());
    values.put("trunkRatio", floor.trunkRatio());
    values.put("criticalShare", floor.criticalShare());
    values.put("loopsPerRoom", floor.loops().loopsPerRoom());
    values.put("chaining", floor.branches().chaining());
    values.put("deadEndMinibosses", floor.branches().deadEndMinibosses());
    values.put("shops", rooms.shops());
    values.put("minibosses", rooms.minibosses());
    values.put("fillerNormal", rooms.normal() / fillers);
    values.put("fillerPuzzle", rooms.puzzle() / fillers);
    values.put("fillerEmpty", rooms.empty() / fillers);
    values.put("fillerCollectible", rooms.collectible() / fillers);
    values.put("questRoomRatio", floor.questRoomRatio());
    values.put("questBundleMax", (double) floor.questBundleMax());
    values.put("difficulty", content.difficulty());
    values.put("enemyInEveryRoom", content.enemiesOf(RoomType.EMPTY).min() > 0 ? 1.0 : 0.0);
    values.put("potionChance", content.potionChance());
    values.put("healingShare", content.healingShare());
    questShares(adaptation.quests(), values);

    return values;
  }

  private static void questShares(QuestWeights quests, Map<String, Double> values) {
    double total = quests.weights().values().stream().mapToDouble(Double::doubleValue).sum();

    Arrays.stream(GoalType.values()).filter(type -> QuestWeights.DEFAULTS.of(type) > 0).forEach(
        type -> values.put("quest" + Names.capitalized(type.name()), total <= 0 ? 0 : quests.of(type) / total));
  }
}
