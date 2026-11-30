package net.dp.rpg.engine.content;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.dp.rpg.engine.floor.type.RoomType;

public record ContentSettings(double difficulty, Map<RoomType, EnemyRange> enemies, double depthBonus,
    List<EnemyWeight> enemyTypes, int enemyDoorClearance, int npcDoorClearance, int spacing, double potionChance,
    int shopOffers, double healingShare) {
  public static final ContentSettings DEFAULTS = defaults();

  public ContentSettings {
    if (difficulty < 0) {
      throw new IllegalArgumentException("difficulty must not be negative: " + difficulty);
    }

    if (healingShare < 0 || healingShare > 1) {
      throw new IllegalArgumentException("healingShare must be within 0..1: " + healingShare);
    }

    enemies = Map.copyOf(enemies);
    enemyTypes = List.copyOf(enemyTypes);
  }

  public EnemyRange enemiesOf(RoomType type) {
    return enemies.getOrDefault(type, new EnemyRange(0, 0));
  }

  public ContentSettings withPotionChance(double value) {
    return new ContentSettings(difficulty, enemies, depthBonus, enemyTypes, enemyDoorClearance, npcDoorClearance,
        spacing, value, shopOffers, healingShare);
  }

  public ContentSettings withDifficulty(double value) {
    return new ContentSettings(value, enemies, depthBonus, enemyTypes, enemyDoorClearance, npcDoorClearance, spacing,
        potionChance, shopOffers, healingShare);
  }

  public ContentSettings withHealingShare(double value) {
    return new ContentSettings(difficulty, enemies, depthBonus, enemyTypes, enemyDoorClearance, npcDoorClearance,
        spacing, potionChance, shopOffers, value);
  }

  public ContentSettings withEnemies(Map<RoomType, EnemyRange> value) {
    return new ContentSettings(difficulty, value, depthBonus, enemyTypes, enemyDoorClearance, npcDoorClearance, spacing,
        potionChance, shopOffers, healingShare);
  }

  private static ContentSettings defaults() {
    Map<RoomType, EnemyRange> enemies = new EnumMap<>(RoomType.class);

    enemies.put(RoomType.NORMAL, new EnemyRange(2, 3));
    enemies.put(RoomType.POWER_FIELD, new EnemyRange(1, 2));
    enemies.put(RoomType.VAULT, new EnemyRange(0, 1));
    enemies.put(RoomType.COLLECTIBLE, new EnemyRange(0, 1));
    enemies.put(RoomType.MINIBOSS, new EnemyRange(2, 3));
    enemies.put(RoomType.BOSS, new EnemyRange(3, 4));

    return new ContentSettings(1.0, enemies, 2.0,
        List.of(new EnemyWeight(ContentTags.SPIDER, 0.85, 0.35), new EnemyWeight(ContentTags.SKELETON, 0.15, 0.65)), 3,
        2, 2, 0.15, 3, 0.0);
  }
}
