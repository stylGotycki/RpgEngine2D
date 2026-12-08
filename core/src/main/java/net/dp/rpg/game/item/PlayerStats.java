package net.dp.rpg.game.item;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class PlayerStats {
  public static final int POTION_SLOTS = 3;

  public static final float SMALL_DURATION = 20f;

  public static final float BIG_DURATION = 50f;

  public static final float BASE_ATTACK_COOLDOWN = 0.45f;

  private static final double DEFENSE_STEP = 0.06;

  private static final double DEFENSE_CAP = 0.6;

  private static final double AGILITY_ATTACK_SPEED = 0.04;

  private final Map<Stat, Integer> base = new EnumMap<>(Stat.class);

  private final ItemDef[] potions = new ItemDef[POTION_SLOTS];

  private final List<ActiveEffect> effects = new ArrayList<>();

  private ItemDef weapon;

  private ItemDef armor;

  private ItemDef ring;

  public static final int START_POINTS = 3;

  public static final int START_CAP = 2;

  public static final Stat[] SKILLS = {Stat.STRENGTH, Stat.AGILITY, Stat.WISDOM};

  public static PlayerStats rolled(Random random) {
    PlayerStats stats = new PlayerStats();

    for (int point = 0; point < START_POINTS; point++) {
      Stat stat;
      do {
        stat = SKILLS[random.nextInt(SKILLS.length)];
      } while (stats.base(stat) >= START_CAP);
      stats.setBase(stat, stats.base(stat) + 1);
    }

    return stats;
  }

  public int base(Stat stat) {
    return base.getOrDefault(stat, 0);
  }

  public void setBase(Stat stat, int value) {
    base.put(stat, Math.max(0, value));
  }

  public int get(Stat stat) {
    int value = base(stat);

    value += equipment().stream().mapToInt(item -> item.bonus(stat)).sum();
    value += effects.stream()
        .filter(active -> active.effect == PotionEffect.STRENGTH && stat == Stat.STRENGTH
            || active.effect == PotionEffect.WISDOM && stat == Stat.WISDOM)
        .mapToInt(active -> active.big ? 4 : 2).sum();

    return Math.max(0, value);
  }

  public WeaponClass weaponClass() {
    return weapon == null ? WeaponClass.FISTS : weapon.weapon();
  }

  public int damage() {
    WeaponClass weaponClass = weaponClass();
    int scaling = weaponClass.scaling() != null ? get(weaponClass.scaling())
        : Math.max(get(Stat.STRENGTH), Math.max(get(Stat.AGILITY), get(Stat.WISDOM)));

    return weaponClass.baseDamage() + 3 * scaling;
  }

  public double attackSpeed() {
    double itemSpeed = weapon == null ? 1.0 : weapon.attackSpeed();

    return weaponClass().attackSpeed() * itemSpeed * (1 + AGILITY_ATTACK_SPEED * get(Stat.AGILITY));
  }

  public float attackCooldown() {
    return (float) (BASE_ATTACK_COOLDOWN / attackSpeed());
  }

  public float moveSpeedMultiplier() {
    return 1f + effect(PotionEffect.SPEED).map(active -> active.big ? 0.6f : 0.3f).orElse(0f);
  }

  public boolean isInvisible() {
    return effect(PotionEffect.INVISIBILITY).isPresent();
  }

  public float damageTaken(float raw) {
    double reduction = Math.min(DEFENSE_CAP, DEFENSE_STEP * get(Stat.DEFENSE));

    return (float) (raw * (1 - reduction));
  }

  public Optional<String> missingRequirement(ItemDef item) {
    return item.requires().entrySet().stream()
        .filter(requirement -> base(requirement.getKey()) < requirement.getValue()).findFirst()
        .map(requirement -> requirement.getKey().shortName() + " " + requirement.getValue());
  }

  public Optional<ItemDef> equip(ItemDef item) {
    if (!item.isEquipment()) {
      throw new IllegalArgumentException("Not equipment: " + item.id());
    }
    if (missingRequirement(item).isPresent()) {
      throw new IllegalStateException("Requirement not met: " + item.id());
    }

    ItemDef previous = equipped(item.category());

    switch (item.category()) {
      case WEAPON -> weapon = item;
      case ARMOR -> armor = item;
      case RING -> ring = item;
      default -> throw new IllegalStateException(
          "Item '%s' of category %s cannot be equipped".formatted(item.id(), item.category()));
    }

    return Optional.ofNullable(previous);
  }

  public int damageWith(ItemDef item) {
    ItemDef[] saved = {weapon, armor, ring};

    switch (item.category()) {
      case WEAPON -> weapon = item;
      case ARMOR -> armor = item;
      case RING -> ring = item;
      default -> {
        return damage();
      }
    }

    int damage = damage();
    weapon = saved[0];
    armor = saved[1];
    ring = saved[2];

    return damage;
  }

  public ItemDef equipped(ItemCategory category) {
    return switch (category) {
      case WEAPON -> weapon;
      case ARMOR -> armor;
      case RING -> ring;
      case POTION, KEY, QUEST -> null;
    };
  }

  public List<ItemDef> equipment() {
    return Stream.of(weapon, armor, ring).filter(Objects::nonNull).collect(Collectors.toCollection(ArrayList::new));
  }

  public int addPotion(ItemDef potion) {
    if (potion.category() != ItemCategory.POTION) {
      throw new IllegalArgumentException("Not a potion: " + potion.id());
    }

    return occupySlot(potion);
  }

  public int addKey(ItemDef key) {
    if (key.category() != ItemCategory.KEY) {
      throw new IllegalArgumentException("Not a key: " + key.id());
    }

    return occupySlot(key);
  }

  public int addToSlot(ItemDef item) {
    return switch (item.category()) {
      case POTION -> addPotion(item);
      case KEY -> addKey(item);
      default -> throw new IllegalArgumentException("Item '%s' does not fit a potion slot".formatted(item.id()));
    };
  }

  private int occupySlot(ItemDef item) {
    for (int slot = 0; slot < POTION_SLOTS; slot++) {
      if (potions[slot] == null) {
        potions[slot] = item;
        return slot;
      }
    }

    return -1;
  }

  public boolean hasKey() {
    return keySlot() >= 0;
  }

  public boolean useKey() {
    int slot = keySlot();

    if (slot < 0) {
      return false;
    }

    potions[slot] = null;
    return true;
  }

  public int discardKeys() {
    int discarded = 0;

    for (int slot = 0; slot < POTION_SLOTS; slot++) {
      if (potions[slot] != null && potions[slot].category() == ItemCategory.KEY) {
        potions[slot] = null;
        discarded++;
      }
    }

    return discarded;
  }

  private int keySlot() {
    for (int slot = 0; slot < POTION_SLOTS; slot++) {
      if (potions[slot] != null && potions[slot].category() == ItemCategory.KEY) {
        return slot;
      }
    }

    return -1;
  }

  public ItemDef potion(int slot) {
    return potions[slot];
  }

  public float usePotion(int slot) {
    ItemDef potion = potions[slot];

    if (potion == null || potion.category() != ItemCategory.POTION) {
      return 0;
    }

    potions[slot] = null;

    if (potion.potion() == PotionEffect.HEAL) {
      return potion.big() ? 60 : 25;
    }

    float duration = potion.big() ? BIG_DURATION : SMALL_DURATION;
    Optional<ActiveEffect> running = effect(potion.potion());

    if (running.isPresent() && (running.get().big || running.get().remaining >= duration)) {
      running.get().remaining = Math.max(running.get().remaining, duration);
    } else {
      running.ifPresent(effects::remove);
      effects.add(new ActiveEffect(potion.potion(), potion.big(), duration));
    }

    return 0;
  }

  public void update(float delta) {
    effects.forEach(active -> active.remaining -= delta);
    effects.removeIf(active -> active.remaining <= 0);
  }

  public List<ActiveEffect> effects() {
    return List.copyOf(effects);
  }

  public Optional<ActiveEffect> effect(PotionEffect effect) {
    return effects.stream().filter(active -> active.effect == effect).findFirst();
  }
}
