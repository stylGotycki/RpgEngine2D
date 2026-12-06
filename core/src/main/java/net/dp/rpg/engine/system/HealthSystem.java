package net.dp.rpg.engine.system;

import net.dp.rpg.engine.component.ComponentStorage;
import net.dp.rpg.engine.component.HealthComponent;
import net.dp.rpg.engine.core.Scene;

public class HealthSystem implements System {
  private final ComponentStorage<HealthComponent> healthComponents;

  public HealthSystem(Scene scene) {
    healthComponents = scene.getComponentStorage(HealthComponent.class);
  }

  @Override
  public void update(float deltaTime) {
    int hSize = healthComponents.size();
    for (int i = 0; i < hSize; i++) {
      HealthComponent health = healthComponents.getByIndex(i);
      if (health.invincibilityTime > 0) {
        health.invincibilityTime -= deltaTime;
      }
    }
  }
}
