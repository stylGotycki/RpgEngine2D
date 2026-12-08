package net.dp.rpg.engine.content;

public final class ContentTags {
  public static final String SPIDER = "spider";

  public static final String SKELETON = "skeleton";

  public static final String MINIBOSS = "miniboss";

  public static final String BOSS = "boss";

  public static final String EQUIPMENT = "equipment";

  public static final String LOOT = "loot";

  public static final String POTION = "potion";

  public static final String HEALING_POTION = "potion-heal";

  public static final String SHOP_OFFER = "shop-offer";

  public static final String VAULT_KEY = "vault-key";

  public static final String QUEST_GIVER = "quest-giver";

  public static final String TALKER_PREFIX = "talker:";

  public static final String QUEST_ITEM_PREFIX = "quest:";

  public static String talker(String dialogueId) {
    return TALKER_PREFIX + dialogueId;
  }

  public static String questItem(String itemId) {
    return QUEST_ITEM_PREFIX + itemId;
  }

  private ContentTags() {
  }
}
