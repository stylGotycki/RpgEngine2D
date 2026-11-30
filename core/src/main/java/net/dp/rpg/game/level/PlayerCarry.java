package net.dp.rpg.game.level;

import net.dp.rpg.engine.component.HealthComponent;
import net.dp.rpg.engine.component.ScriptComponent;
import net.dp.rpg.engine.core.Scene;
import net.dp.rpg.game.script.PlayerScript;

public record PlayerCarry(float health, int skillPoints) {
  public static final PlayerCarry NONE = new PlayerCarry(0, 0);

  public static PlayerCarry capture(Scene scene, int player) {
    HealthComponent health = scene.getComponentStorage(HealthComponent.class).getByEntity(player);
    ScriptComponent script = scene.getComponentStorage(ScriptComponent.class).getByEntity(player);
    int points =
        script != null && script.script instanceof PlayerScript playerScript ? playerScript.getAvailableSkillPoints()
            : 0;

    return new PlayerCarry(health == null ? 0 : health.health, points);
  }

  public boolean hasHealth() {
    return health >= 1;
  }

  public float healthFor(float maxHealth) {
    return hasHealth() ? Math.min(health, maxHealth) : maxHealth;
  }
}
