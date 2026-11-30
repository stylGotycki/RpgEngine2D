package net.dp.rpg.game.level;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Vector2;
import java.util.Random;
import net.dp.rpg.engine.Engine;
import net.dp.rpg.engine.Scene;
import net.dp.rpg.engine.components.HealthComponent;
import net.dp.rpg.engine.components.TransformComponent;
import net.dp.rpg.engine.content.ContentKind;
import net.dp.rpg.engine.content.ContentSpot;
import net.dp.rpg.engine.content.ContentTags;
import net.dp.rpg.engine.floor.RandomSource;
import net.dp.rpg.engine.quest.Quest;
import net.dp.rpg.engine.quest.QuestGoal;
import net.dp.rpg.game.TileFloor;
import net.dp.rpg.game.TileRoom;
import net.dp.rpg.game.dialogue.DialogueController;
import net.dp.rpg.game.enemy.EnemyRegistry;
import net.dp.rpg.game.item.ItemDef;
import net.dp.rpg.game.item.LootTable;
import net.dp.rpg.game.item.PlayerStats;
import net.dp.rpg.game.level.entities.EnemyEntityCreator;
import net.dp.rpg.game.level.entities.ItemPickupCreator;
import net.dp.rpg.game.level.events.GameMessageEvent;
import net.dp.rpg.game.level.events.HealthChangeEvent;
import net.dp.rpg.game.quest.QuestHooks;
import net.dp.rpg.game.quest.QuestRewards;
import net.dp.rpg.game.scripts.PlayerScript;

final class LevelQuestHooks implements QuestHooks {
  private final long seed;

  private final Scene scene;

  private final TextureAtlas atlas;

  private final TileFloor floor;

  private final int player;

  private final DialogueController dialogues;

  private final EnemyRegistry enemies;

  private final LootTable loot;

  private final PlayerStats stats;

  LevelQuestHooks(long seed, Scene scene, TextureAtlas atlas, TileFloor floor, int player, DialogueController dialogues,
      EnemyRegistry enemies, LootTable loot, PlayerStats stats) {
    this.seed = seed;
    this.scene = scene;
    this.atlas = atlas;
    this.floor = floor;
    this.player = player;
    this.dialogues = dialogues;
    this.enemies = enemies;
    this.loot = loot;
    this.stats = stats;
  }

  @Override
  public void reward(Quest quest) {
    Random random = RandomSource.derive(seed, "reward:" + quest.id());
    String text = switch (QuestRewards.roll(random)) {
      case POTION -> drop(loot.resolve(ContentTags.POTION, random, quest.depth()));
      case EQUIPMENT -> drop(equipmentReward(quest, random));
      case SKILL_POINT -> {
        if (LevelBuilder.scriptOf(scene, player) instanceof PlayerScript playerScript) {
          playerScript.addSkillPoint();
        }
        yield "darmowy punkt umiejętności (X)";
      }
      case HEAL -> {
        HealthComponent health = scene.getComponentStorage(HealthComponent.class).getByEntity(player);
        health.addHealth(health.maxHealth);
        Engine.eventBus.publish(HealthChangeEvent.class, e -> e.currentHealth = health.health);
        yield "pełne leczenie";
      }
    };
    Engine.eventBus.publish(GameMessageEvent.class, e -> e.text = "Nagroda: " + text);
  }

  @Override
  public void respawnChallenge(Quest quest, QuestGoal goal) {
    TileRoom room = floor.getRooms().get(goal.rooms().get(0));
    EnemyEntityCreator creator = new EnemyEntityCreator(scene, atlas, player, dialogues);
    for (ContentSpot spot : room.content().ofKind(ContentKind.ENEMY)) {
      creator.create(enemies.get(spot.tag()), LevelBuilder.worldX(room, spot.x()), LevelBuilder.worldY(room, spot.y()),
          floor, room);
    }
    creator.dispose();
    Engine.eventBus.publish(GameMessageEvent.class, e -> e.text = "Przeciwnicy wrócili. Spróbuj jeszcze raz!");
  }

  private ItemDef equipmentReward(Quest quest, Random random) {
    for (int attempt = 0; attempt < 12; attempt++) {
      ItemDef item = loot.resolve(quest.rewardTag(), random, quest.depth());
      if (stats.missingRequirement(item).isEmpty()) {
        return item;
      }
    }
    return loot.resolve(ContentTags.POTION, random, quest.depth());
  }

  private String drop(ItemDef item) {
    ItemPickupCreator creator = new ItemPickupCreator(scene, atlas);
    Vector2 at = scene.getComponentStorage(TransformComponent.class).getByEntity(player).position;
    creator.create(item, at.x, at.y, null);
    creator.dispose();
    return item.name();
  }
}
