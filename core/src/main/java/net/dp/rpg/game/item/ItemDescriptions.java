package net.dp.rpg.game.item;

import java.util.ArrayList;
import java.util.List;

public final class ItemDescriptions {
  private static final String RED = "[#E85A4F]";

  private static final String GREEN = "[#7FD36B]";

  private static final String GREY = "[#A8A8A8]";

  private static final String END = "[]";

  private ItemDescriptions() {
  }

  public static List<String> describe(ItemDef item, PlayerStats stats, boolean shop) {
    List<String> lines = new ArrayList<>();

    lines.add(item.name());
    lines.add(GREY + category(item) + END);

    if (item.category() == ItemCategory.QUEST) {
      lines.add(GREEN + "Needed for a quest" + END);
    } else if (item.category() == ItemCategory.KEY) {
      lines.add(GREEN + "Opens a vault on this floor" + END);
      lines.add(GREY + "Uses a potion slot. Lost on the next floor." + END);
    } else if (item.category() == ItemCategory.POTION) {
      lines.add(GREEN + potion(item) + END);
    } else {
      String bonuses = bonuses(item);

      if (!bonuses.isEmpty()) {
        lines.add(GREEN + bonuses + END);
      }
      if (item.attackSpeed() != 1.0) {
        lines.add(GREEN + "Attack speed " + Math.round(item.attackSpeed() * 100) + "%" + END);
      }
      if (item.category() == ItemCategory.WEAPON || item.category() == ItemCategory.RING
          || item.bonus(Stat.STRENGTH) != 0 || item.bonus(Stat.AGILITY) != 0 || item.bonus(Stat.WISDOM) != 0) {
        int now = stats.damage();
        int then = stats.damageWith(item);
        String colour = then > now ? GREEN : then < now ? RED : GREY;

        lines.add(colour + "ATK " + now + " -> " + then + END);
      }
      if (!item.requires().isEmpty()) {
        lines.add(requirements(item, stats));
      }
    }

    lines.add(shop ? "[[E] Choose (1 of 3 stays)" : "[[E] Pick up");

    return lines;
  }

  private static String category(ItemDef item) {
    return switch (item.category()) {
      case WEAPON -> switch (item.weapon()) {
        case SWORD -> "Weapon: sword (strength)";
        case STAFF -> "Weapon: staff (intelligence)";
        case KNIVES -> "Weapon: knives (agility)";
        case UNIQUE -> "Unique weapon";
        case FISTS -> "Fists";
      };
      case ARMOR -> "Armor";
      case RING -> "Ring";
      case POTION -> item.big() ? "Large potion (50 s)" : "Small potion (20 s)";
      case KEY -> "Key";
      case QUEST -> "Quest item";
    };
  }

  private static String potion(ItemDef item) {
    boolean big = item.big();

    return switch (item.potion()) {
      case HEAL -> "+" + (big ? 60 : 25) + " HP at once";
      case STRENGTH -> "STR +" + (big ? 4 : 2);
      case WISDOM -> "INT +" + (big ? 4 : 2);
      case SPEED -> "Speed +" + (big ? 60 : 30) + "%";
      case INVISIBILITY -> "Enemies cannot see you";
    };
  }

  private static String bonuses(ItemDef item) {
    StringBuilder text = new StringBuilder();

    for (Stat stat : Stat.values()) {
      int value = item.bonus(stat);

      if (value != 0) {
        text.append(text.isEmpty() ? "" : "  ").append(stat.shortName()).append(value > 0 ? " +" : " ").append(value);
      }
    }

    return text.toString();
  }

  private static String requirements(ItemDef item, PlayerStats stats) {
    StringBuilder text = new StringBuilder("Requires:");

    for (Stat stat : Stat.values()) {
      Integer required = item.requires().get(stat);

      if (required != null) {
        boolean met = stats.base(stat) >= required;
        text.append(' ').append(met ? GREY : RED).append(stat.shortName()).append(' ').append(required).append(END);
      }
    }

    return text.toString();
  }

  public static String join(List<String> lines) {
    return String.join("\n", lines);
  }
}
