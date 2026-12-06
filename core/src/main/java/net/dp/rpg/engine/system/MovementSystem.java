package net.dp.rpg.engine.system;

import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.utils.ObjectMap;
import com.badlogic.gdx.utils.OrderedMap;
import net.dp.rpg.engine.component.BoundingComponent;
import net.dp.rpg.engine.component.CameraComponent;
import net.dp.rpg.engine.component.ComponentStorage;
import net.dp.rpg.engine.component.FollowComponent;
import net.dp.rpg.engine.component.LightComponent;
import net.dp.rpg.engine.component.MoveComponent;
import net.dp.rpg.engine.component.MultiSpriteComponent;
import net.dp.rpg.engine.component.PhysicalBodyComponent;
import net.dp.rpg.engine.component.SpriteComponent;
import net.dp.rpg.engine.component.TransformComponent;
import net.dp.rpg.engine.core.Scene;
import net.dp.rpg.engine.sprite.SpriteId;

public class MovementSystem implements System {
  private final ComponentStorage<TransformComponent> transformComponents;
  private final ComponentStorage<PhysicalBodyComponent> bodyComponents;
  private final ComponentStorage<MoveComponent> moveComponents;
  private final ComponentStorage<FollowComponent> followComponents;
  private final ComponentStorage<BoundingComponent> boundingComponents;
  private final ComponentStorage<MultiSpriteComponent> multiSpriteComponents;
  private final ComponentStorage<SpriteComponent> spriteComponents;
  private final ComponentStorage<CameraComponent> cameraComponents;
  private final ComponentStorage<LightComponent> lightComponents;

  private final Vector2 tempTargetPos = new Vector2();

  public MovementSystem(Scene scene) {
    transformComponents = scene.getComponentStorage(TransformComponent.class);
    bodyComponents = scene.getComponentStorage(PhysicalBodyComponent.class);
    moveComponents = scene.getComponentStorage(MoveComponent.class);
    followComponents = scene.getComponentStorage(FollowComponent.class);
    boundingComponents = scene.getComponentStorage(BoundingComponent.class);
    multiSpriteComponents = scene.getComponentStorage(MultiSpriteComponent.class);
    spriteComponents = scene.getComponentStorage(SpriteComponent.class);
    cameraComponents = scene.getComponentStorage(CameraComponent.class);
    lightComponents = scene.getComponentStorage(LightComponent.class);
  }

  @Override
  public void update(float deltaTime) {
    updatePositions(deltaTime);
    bodyToTransform();
    follow(deltaTime);
    boundPositions(deltaTime);
    transformToSprite();
    transformToCamera();
    transformToLight();
  }

  public void updatePositions(float delta) {
    int vSize = moveComponents.size();
    for (int i = 0; i < vSize; i++) {
      MoveComponent move = moveComponents.getByIndex(i);
      if (move.velocity.len() != 0) {
        TransformComponent transform = transformComponents.getByEntity(moveComponents.getEntity(i));
        transform.position.mulAdd(move.velocity, delta);
      }
    }
  }

  public void follow(float delta) {
    int fSize = followComponents.size();
    for (int i = 0; i < fSize; i++) {
      FollowComponent followComponent = followComponents.getByIndex(i);
      int following = followComponents.getEntity(i);
      int target = followComponent.targetEntity;
      if (transformComponents.hasComponent(following)) {
        Vector2 position = transformComponents.getByEntity(following).position;
        TransformComponent targetTransform = transformComponents.getByEntity(target);
        if (targetTransform == null) {
          continue;
        }
        Vector2 targetPosition = targetTransform.position;
        tempTargetPos.set(targetPosition);
        if (boundingComponents.hasComponent(following)) {
          BoundingComponent bound = boundingComponents.getByIndex(i);
          tempTargetPos.x = MathUtils.clamp(tempTargetPos.x, bound.minX, bound.maxX);
          tempTargetPos.y = MathUtils.clamp(tempTargetPos.y, bound.minY, bound.maxY);
        }
        lerp(position, followComponent.lerp, delta, tempTargetPos);
      }
    }
  }

  public void boundPositions(float delta) {
    int bSize = boundingComponents.size();
    for (int i = 0; i < bSize; i++) {
      int entity = boundingComponents.getEntity(i);
      if (transformComponents.hasComponent(entity)) {
        BoundingComponent bound = boundingComponents.getByIndex(i);
        Vector2 position = transformComponents.getByEntity(entity).position;
        tempTargetPos.x = MathUtils.clamp(position.x, bound.minX, bound.maxX);
        tempTargetPos.y = MathUtils.clamp(position.y, bound.minY, bound.maxY);
        bound.isInside = position.epsilonEquals(tempTargetPos, bound.insideTolerance);
        if (bound.smoothCorrection) {
          if (bound.useLerp) {
            lerp(position, bound.lerp, delta, tempTargetPos);
          } else {
            position.x += (tempTargetPos.x - position.x) * delta * bound.speed;
            position.y += (tempTargetPos.y - position.y) * delta * bound.speed;
          }
        } else {
          position.set(tempTargetPos);
        }
      }
    }
  }

  public void bodyToTransform() {
    int bSize = bodyComponents.size();
    for (int i = 0; i < bSize; i++) {
      int entity = bodyComponents.getEntity(i);
      if (transformComponents.hasComponent(entity)) {
        Body body = bodyComponents.getByIndex(i).body;
        TransformComponent transform = transformComponents.getByEntity(entity);
        if (!transform.changed) {
          transform.position.set(body.getPosition());
          transform.rotation = body.getTransform().getRotation();
        }
      }
    }
  }

  public void transformToSprite() {
    int sSize = multiSpriteComponents.size();
    for (int i = 0; i < sSize; i++) {
      int entity = multiSpriteComponents.getEntity(i);
      if (transformComponents.hasComponent(entity)) {
        MultiSpriteComponent multiSpriteComponent = multiSpriteComponents.getByIndex(i);
        OrderedMap<SpriteId, SpriteComponent> sprites = multiSpriteComponent.sprites;
        ObjectMap.Keys<SpriteId> keys = sprites.keys();
        for (SpriteId key : keys) {
          TransformComponent transform = transformComponents.getByEntity(entity);
          SpriteComponent spriteComponent = sprites.get(key);
          spriteComponent.sprite.setOriginBasedPosition(transform.position.x, transform.position.y);
          if (!spriteComponent.fixedRotation) {
            spriteComponent.sprite.setRotation(transform.rotation * MathUtils.radDeg);
          }
        }
      }
    }

    sSize = spriteComponents.size();
    for (int i = 0; i < sSize; i++) {
      int entity = spriteComponents.getEntity(i);
      if (transformComponents.hasComponent(entity)) {
        SpriteComponent spriteComponent = spriteComponents.getByIndex(i);
        TransformComponent transform = transformComponents.getByEntity(entity);
        spriteComponent.sprite.setOriginBasedPosition(transform.position.x, transform.position.y);
        if (!(spriteComponent.fixedRotation)) {
          spriteComponent.sprite.setRotation(transform.rotation * MathUtils.radDeg);
        }
      }
    }
  }

  public void transformToCamera() {
    int cSize = cameraComponents.size();
    for (int i = 0; i < cSize; i++) {
      int entity = cameraComponents.getEntity(i);
      if (transformComponents.hasComponent(entity)) {
        Camera camera = cameraComponents.getByIndex(i).camera;
        TransformComponent transform = transformComponents.getByEntity(entity);
        camera.position.x = transform.position.x;
        camera.position.y = transform.position.y;
        camera.update();
      }
    }
  }

  public void transformToLight() {
    int lSize = lightComponents.size();
    for (int i = 0; i < lSize; i++) {
      int entity = lightComponents.getEntity(i);
      LightComponent lightComponent = lightComponents.getByEntity(entity);
      if (lightComponent.light.getBody() == null && transformComponents.hasComponent(entity)) {
        TransformComponent transform = transformComponents.getByEntity(entity);
        lightComponent.light.setPosition(transform.position);
      }
    }
  }

  private void lerp(Vector2 position, float lerp, float delta, Vector2 target) {
    position.x += lerp * delta * (target.x - position.x);
    position.y += lerp * delta * (target.y - position.y);
  }
}
