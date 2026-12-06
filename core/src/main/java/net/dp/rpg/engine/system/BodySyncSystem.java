package net.dp.rpg.engine.system;

import com.badlogic.gdx.physics.box2d.Body;
import net.dp.rpg.engine.component.ComponentStorage;
import net.dp.rpg.engine.component.PhysicalBodyComponent;
import net.dp.rpg.engine.component.TransformComponent;
import net.dp.rpg.engine.core.Scene;

public class BodySyncSystem implements System {
  private final ComponentStorage<PhysicalBodyComponent> bodyComponents;
  private final ComponentStorage<TransformComponent> transformComponents;

  public BodySyncSystem(Scene scene) {
    bodyComponents = scene.getComponentStorage(PhysicalBodyComponent.class);
    transformComponents = scene.getComponentStorage(TransformComponent.class);
  }

  @Override
  public void update(float deltaTime) {
    int bSize = bodyComponents.size();
    for (int i = 0; i < bSize; i++) {
      int entity = bodyComponents.getEntity(i);
      if (transformComponents.hasComponent(entity)) {
        TransformComponent transform = transformComponents.getByEntity(entity);
        if (transform.changed) {
          Body body = bodyComponents.getByIndex(i).body;
          body.setTransform(transform.position, transform.rotation);
          transform.changed = false;
        }
      }
    }
  }
}
