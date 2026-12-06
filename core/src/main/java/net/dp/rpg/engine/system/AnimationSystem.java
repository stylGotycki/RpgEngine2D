package net.dp.rpg.engine.system;

import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.utils.ObjectMap;
import com.badlogic.gdx.utils.OrderedMap;
import net.dp.rpg.engine.animation.AnimationId;
import net.dp.rpg.engine.animation.AnimationSet;
import net.dp.rpg.engine.component.AnimationComponent;
import net.dp.rpg.engine.component.ComponentStorage;
import net.dp.rpg.engine.component.MultiAnimationComponent;
import net.dp.rpg.engine.component.MultiSpriteComponent;
import net.dp.rpg.engine.component.SpriteComponent;
import net.dp.rpg.engine.core.Scene;
import net.dp.rpg.engine.sprite.SpriteId;

public class AnimationSystem implements System {
  private final ComponentStorage<MultiSpriteComponent> multiSpriteComponents;
  private final ComponentStorage<MultiAnimationComponent> multiAnimationComponents;
  private final ComponentStorage<SpriteComponent> spriteComponents;
  private final ComponentStorage<AnimationComponent> animationComponents;

  public AnimationSystem(Scene scene) {
    multiSpriteComponents = scene.getComponentStorage(MultiSpriteComponent.class);
    multiAnimationComponents = scene.getComponentStorage(MultiAnimationComponent.class);
    spriteComponents = scene.getComponentStorage(SpriteComponent.class);
    animationComponents = scene.getComponentStorage(AnimationComponent.class);
  }

  @Override
  public void update(float deltaTime) {
    updateAnimations(deltaTime);
    updateMultiAnimations(deltaTime);
  }

  public void updateMultiAnimations(float delta) {
    int aSize = multiAnimationComponents.size();
    for (int i = 0; i < aSize; i++) {
      int entity = multiAnimationComponents.getEntity(i);
      if (multiSpriteComponents.hasComponent(entity)) {
        OrderedMap<SpriteId, AnimationSet<? extends AnimationId>> animations =
            multiAnimationComponents.getByIndex(i).animationSets;
        OrderedMap<SpriteId, SpriteComponent> sprites = multiSpriteComponents.getByEntity(entity).sprites;
        ObjectMap.Keys<SpriteId> keys = sprites.keys();

        for (SpriteId key : keys) {
          AnimationSet<? extends AnimationId> animation = animations.get(key);
          if (animation != null) {
            sprites.get(key).sprite.setRegion(animation.getKeyFrame(delta));
          }
        }
      }
    }
  }

  public void updateAnimations(float delta) {
    int aSize = animationComponents.size();
    for (int i = 0; i < aSize; i++) {
      int entity = animationComponents.getEntity(i);
      if (spriteComponents.hasComponent(entity)) {
        AnimationSet<? extends AnimationId> animationSet = animationComponents.getByIndex(i).animationSet;
        Sprite sprite = spriteComponents.getByEntity(entity).sprite;

        sprite.setRegion(animationSet.getKeyFrame(delta));
      }
    }
  }
}
