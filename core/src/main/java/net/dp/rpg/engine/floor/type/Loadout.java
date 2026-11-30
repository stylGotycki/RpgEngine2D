package net.dp.rpg.engine.floor.type;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.dp.rpg.engine.floor.type.policy.AtMost;
import net.dp.rpg.engine.floor.type.policy.Disabled;
import net.dp.rpg.engine.floor.type.policy.Exactly;
import net.dp.rpg.engine.floor.type.policy.Expected;
import net.dp.rpg.engine.floor.type.policy.FillerWeight;
import net.dp.rpg.engine.floor.type.policy.PerFloorChance;

public final class Loadout {
  private final Map<AbilityPhase, List<LoadoutCharge>> charges = new EnumMap<>(AbilityPhase.class);

  private final List<RoomTypeDefinition> fillers;

  private Loadout(List<RoomTypeDefinition> fillers) {
    this.fillers = fillers;

    Arrays.stream(AbilityPhase.values()).forEach(phase -> charges.put(phase, new ArrayList<>()));
  }

  public static Loadout roll(RoomTypes types, Random random) {
    Loadout loadout = new Loadout(types.fillers());

    for (RoomTypeDefinition definition : types.all()) {
      int count = switch (definition.policy()) {
        case Exactly exactly -> exactly.count();
        case AtMost atMost -> atMost.count();
        case PerFloorChance chance -> random.nextDouble() < chance.chance() ? 1 : 0;
        case Expected expected -> expected.roll(random);
        case FillerWeight ignored -> 0;
        case Disabled ignored -> 0;
      };

      if (count > 0) {
        boolean mandatory = definition.policy() instanceof Exactly || definition.policy() instanceof PerFloorChance
            || definition.policy() instanceof Expected;

        loadout.charges.get(definition.phase()).add(new LoadoutCharge(definition, count, mandatory));
      }
    }

    return loadout;
  }

  public List<LoadoutCharge> charges(AbilityPhase phase) {
    return List.copyOf(charges.get(phase));
  }

  public boolean hasCharge(AbilityPhase phase, RoomType type) {
    return charges.get(phase).stream().anyMatch(charge -> charge.type() == type && charge.remaining() > 0);
  }

  public RoomType next(AbilityPhase phase, int opportunitiesLeft, Random random) {
    return next(phase, opportunitiesLeft, null, random);
  }

  public RoomType next(AbilityPhase phase, int opportunitiesLeft, RoomType fallback, Random random) {
    List<LoadoutCharge> pending = new ArrayList<>();

    charges.get(phase).stream().filter(charge -> charge.remaining() > 0 && !structural(charge.definition().slot()))
        .forEach(pending::add);
    pending.sort(Comparator.comparingInt(LoadoutCharge::remaining).reversed());

    for (LoadoutCharge charge : pending) {
      double opportunities = Math.max(charge.remaining(), opportunitiesLeft);

      if (random.nextDouble() < charge.remaining() / opportunities) {
        return charge.type();
      }
    }

    return fallback == null ? drawFiller(random) : fallback;
  }

  private static boolean structural(SlotPreference slot) {
    return slot == SlotPreference.CRITICAL_TERMINAL;
  }

  public void spend(AbilityPhase phase, RoomType type) {
    for (LoadoutCharge charge : charges.get(phase)) {
      if (charge.type() == type && charge.remaining() > 0) {
        charge.remaining--;

        return;
      }
    }
  }

  public RoomType drawFiller(Random random) {
    double total = fillers.stream().mapToDouble(RoomTypeDefinition::fillerWeight).sum();
    double roll = random.nextDouble() * total;

    for (RoomTypeDefinition definition : fillers) {
      roll -= definition.fillerWeight();

      if (roll <= 0.0) {
        return definition.type();
      }
    }

    return fillers.get(fillers.size() - 1).type();
  }

  public List<RoomType> unspentMandatory() {
    List<RoomType> unspent = new ArrayList<>();

    charges.values().forEach(list -> list.stream().filter(charge -> charge.mandatory() && charge.remaining() > 0)
        .forEach(charge -> unspent.add(charge.type())));

    return unspent;
  }

}
