package net.dp.rpg.engine.core;

import lombok.Getter;
import net.dp.rpg.engine.component.Component;

public abstract class EntityScript extends Script {
  @Getter
  private Scene scene;

  @Getter
  private int entity;

  final void setOwners(EngineServices engine, Scene scene, int entity) {
    this.engine = engine;
    this.scene = scene;
    this.entity = entity;
  }

  public void onStart() {
  }

  public void onCollision(int otherEntity, short category, short otherCategory) {
  }

  public void onEndCollision(int otherEntity, short category, short otherCategory) {
  }

  public float modifyIncomingDamage(int attacker, float damage) {
    return damage;
  }

  public void onDamage() {
  }

  public void onDeath() {
  }

  protected final <T extends Component> T getComponent(Class<T> componentClass) {
    return scene.getComponentStorage(componentClass).getByEntity(entity);
  }
}
