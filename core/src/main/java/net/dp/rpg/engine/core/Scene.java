package net.dp.rpg.engine.core;

import box2dLight.PointLight;
import box2dLight.RayHandler;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import java.util.BitSet;
import java.util.concurrent.atomic.AtomicBoolean;

import com.badlogic.gdx.utils.IntArray;
import lombok.Getter;
import net.dp.rpg.engine.component.AnimationComponent;
import net.dp.rpg.engine.component.AttackComponent;
import net.dp.rpg.engine.component.BoundingComponent;
import net.dp.rpg.engine.component.CameraComponent;
import net.dp.rpg.engine.component.Component;
import net.dp.rpg.engine.component.ComponentStorage;
import net.dp.rpg.engine.component.FactionComponent;
import net.dp.rpg.engine.component.FollowComponent;
import net.dp.rpg.engine.component.HealthComponent;
import net.dp.rpg.engine.component.LightComponent;
import net.dp.rpg.engine.component.MoveComponent;
import net.dp.rpg.engine.component.MultiAnimationComponent;
import net.dp.rpg.engine.component.MultiSpriteComponent;
import net.dp.rpg.engine.component.PeriodicAttackComponent;
import net.dp.rpg.engine.component.PhysicalBodyComponent;
import net.dp.rpg.engine.component.ScriptComponent;
import net.dp.rpg.engine.component.SpriteComponent;
import net.dp.rpg.engine.component.TransformComponent;
import net.dp.rpg.engine.input.EngineInputAdapter;
import net.dp.rpg.engine.input.InputListener;
import net.dp.rpg.engine.physics.CollisionDispatcher;
import net.dp.rpg.engine.sprite.DefaultSpriteId;
import net.dp.rpg.engine.system.*;
import net.dp.rpg.engine.system.System;
import net.dp.rpg.engine.tile.TileMapData;
import net.dp.rpg.engine.tile.TileSystem;
import net.dp.rpg.engine.tile.room.RoomGeometry;
import net.dp.rpg.game.appearance.PlayerSpriteId;
import net.dp.rpg.game.entity.FixtureCategory;

public class Scene implements Disposable {
  private final EngineServices engine;
  @Getter
  private final World physicalWorld = new World(new Vector2(0, 0), true);
  private final CollisionDispatcher collisionDispatcher;

  @Getter
  private TileSystem tileSystem;
  @Getter
  private TileMapData tileMap;
  @Getter
  private float tileTransformX;
  @Getter
  private float tileTransformY;

  @Getter
  private final Gui gui = new Gui();

  @Getter
  private OrthographicCamera activeCamera =
      new OrthographicCamera(20, (float) Gdx.graphics.getHeight() / Gdx.graphics.getWidth() * 20);

  private int nextEntity = 0;
  private final IntArray freeEntities = new IntArray();
  private final BitSet validEntities = new BitSet();
  private final Array<ComponentStorage<? extends Component>> componentStorages = new Array<>();
  private final IntArray toDeleteEntities = new IntArray();
  private final Array<Fixture> toDeleteFixtures = new Array<>();

  private SceneScript sceneScript;
  private Array<EntityScript> pendingScripts = new Array<>();

  private final EngineInputAdapter inputAdapter;

  private final Array<System> prePhysicsSystems = new Array<>();
  private final Array<System> postPhysicsSystems = new Array<>();
  private final BodySyncSystem bodySyncSystem;
  private final MovementSystem movementSystem;
  private final AnimationSystem animationSystem;
  private final HealthSystem healthSystem;
  private final CombatSystem combatSystem;

  @Getter
  private final RayHandler rayHandler = new RayHandler(physicalWorld);

  Scene(EngineServices engine, EngineInputAdapter inputAdapter) {
    this.engine = engine;
    this.inputAdapter = inputAdapter;

    componentStorages.add(new ComponentStorage<>(MoveComponent.class));
    componentStorages.add(new ComponentStorage<>(TransformComponent.class));
    componentStorages.add(new ComponentStorage<>(PhysicalBodyComponent.class));
    componentStorages.add(new ComponentStorage<>(MultiSpriteComponent.class));
    componentStorages.add(new ComponentStorage<>(ScriptComponent.class));
    componentStorages.add(new ComponentStorage<>(CameraComponent.class));
    componentStorages.add(new ComponentStorage<>(FollowComponent.class));
    componentStorages.add(new ComponentStorage<>(BoundingComponent.class));
    componentStorages.add(new ComponentStorage<>(HealthComponent.class));
    componentStorages.add(new ComponentStorage<>(LightComponent.class));
    componentStorages.add(new ComponentStorage<>(MultiAnimationComponent.class));
    componentStorages.add(new ComponentStorage<>(SpriteComponent.class));
    componentStorages.add(new ComponentStorage<>(AnimationComponent.class));
    componentStorages.add(new ComponentStorage<>(AttackComponent.class));
    componentStorages.add(new ComponentStorage<>(FactionComponent.class));
    componentStorages.add(new ComponentStorage<>(PeriodicAttackComponent.class));

    bodySyncSystem = new BodySyncSystem(this);
    movementSystem = new MovementSystem(this);
    animationSystem = new AnimationSystem(this);
    healthSystem = new HealthSystem(this);
    combatSystem = new CombatSystem(this);

    collisionDispatcher = new CollisionDispatcher(this, combatSystem);
    physicalWorld.setContactListener(collisionDispatcher);

    RayHandler.useDiffuseLight(true);
  }

  public <T extends Component> void addComponentStorage(ComponentStorage<T> storage) {
    if(getComponentStorage(storage.getComponentClass()) == null)
      componentStorages.add(storage);
  }

  public void addPrePhysicsSystem(System system) {
    prePhysicsSystems.add(system);
  }

  public void addPostPhysicsSystem(System system) {
    postPhysicsSystems.add(system);
  }

  public <T extends Component> void addComponent(int entity, T component) {
    if (component instanceof MultiAnimationComponent
        && (getComponentStorage(AnimationComponent.class).hasComponent(entity)
            || getComponentStorage(SpriteComponent.class).hasComponent(entity))) {
      throw new IllegalStateException(
          "Cannot add MultiAnimationComponent: entity already has AnimationComponent or SpriteComponent.");
    } else if (component instanceof AnimationComponent
        && (getComponentStorage(MultiAnimationComponent.class).hasComponent(entity)
            || getComponentStorage(MultiSpriteComponent.class).hasComponent(entity))) {
      throw new IllegalStateException(
          "Cannot add AnimationComponent: entity already has MultiAnimationComponent or MultiSpriteComponent.");
    } else if (component instanceof MultiSpriteComponent
        && getComponentStorage(SpriteComponent.class).hasComponent(entity)) {
      throw new IllegalStateException("Cannot add MultiSpriteComponent: entity already has SpriteComponent.");
    } else if (component instanceof SpriteComponent
        && getComponentStorage(MultiSpriteComponent.class).hasComponent(entity)) {
      throw new IllegalStateException("Cannot add SpriteComponent: entity already has MultiSpriteComponent.");
    }
    getComponentStorage((Class<T>) component.getClass()).add(entity, component);
    if (component instanceof ScriptComponent scriptComp) {
      scriptComp.script.setOwners(engine, this, entity);
      if (scriptComp.script instanceof InputListener) {
        inputAdapter.addListener((InputListener) scriptComp.script);
      }
      if (engine.getActiveScene() == this) {
        pendingScripts.add(scriptComp.script);
      }
    } else if ((component instanceof MultiSpriteComponent || component instanceof SpriteComponent
        || component instanceof CameraComponent || component instanceof LightComponent)
        && !getComponentStorage(TransformComponent.class).hasComponent(entity)) {
      addComponent(entity, new TransformComponent(new Vector2(0, 0), 0, 1));
    } else if (component instanceof PhysicalBodyComponent bodyComponent
        && !getComponentStorage(TransformComponent.class).hasComponent(entity)) {
      addComponent(entity, new TransformComponent(
          new Vector2(bodyComponent.body.getPosition().x, bodyComponent.body.getPosition().y), 0, 1));
    } else if (component instanceof MultiAnimationComponent animationComponent
        && !getComponentStorage(MultiSpriteComponent.class).hasComponent(entity)) {
      MultiSpriteComponent spriteComponent = new MultiSpriteComponent();
      spriteComponent.add(new SpriteComponent(new Sprite(), false), DefaultSpriteId.DEFAULT);
      if (animationComponent.animationSets.size > 0) {
        spriteComponent.sprites.get(DefaultSpriteId.DEFAULT).sprite
            .setRegion(animationComponent.animationSets.get(PlayerSpriteId.BODY).getKeyFrame(0));
      }
      addComponent(entity, spriteComponent);
    } else if (component instanceof AnimationComponent animationComponent
        && !getComponentStorage(SpriteComponent.class).hasComponent(entity)) {
      SpriteComponent spriteComponent = new SpriteComponent(new Sprite(), false);
      spriteComponent.sprite.setRegion(animationComponent.animationSet.getKeyFrame(0));
      addComponent(entity, spriteComponent);
    }
  }

  public <T extends Component> void removeComponent(int entity, T component) {
    getComponentStorage((Class<T>) component.getClass()).remove(entity);
    if (component instanceof ScriptComponent scriptComp && scriptComp.script instanceof InputListener listener) {
      inputAdapter.removeListener(listener);
    }
    if (component instanceof Disposable disposable)
      disposable.dispose();
  }

  public <T extends Component> T getComponent(int entity, Class<T> componentClass) {
    return getComponentStorage(componentClass).getByEntity(entity);
  }

  public Body createBodyComponent(int entity, BodyDef bodyDef) {
    Body body = physicalWorld.createBody(bodyDef);
    body.setUserData(entity);
    addComponent(entity, new PhysicalBodyComponent(body));
    return body;
  }

  public PointLight createPointLightComponent(int entity, int rays, Color color, float distance, boolean xRay) {
    PointLight light = new PointLight(rayHandler, rays, color, distance, 0, 0);
    if (getComponentStorage(PhysicalBodyComponent.class).hasComponent(entity)) {
      Body body = getComponentStorage(PhysicalBodyComponent.class).getByEntity(entity).body;
      light.attachToBody(body);
      light.setPosition(body.getPosition());
    } else if (getComponentStorage(TransformComponent.class).hasComponent(entity)) {
      light.setPosition(getComponentStorage(TransformComponent.class).getByEntity(entity).position);
    }
    addComponent(entity, new LightComponent(light));
    light.setXray(xRay);
    light.setSoftnessLength(4f);
    return light;
  }

  public Fixture createFixture(int entity, FixtureDef fixtureDef) {
    Body body = getComponentStorage(PhysicalBodyComponent.class).getByEntity(entity).body;
    return body.createFixture(fixtureDef);
  }

  public void setFixtureToDelete(Fixture fixture) {
    toDeleteFixtures.add(fixture);
  }

  public <T extends Component> ComponentStorage<T> getComponentStorage(Class<T> componentClass) {
    for (int i = 0; i < componentStorages.size; i++) {
      ComponentStorage<? extends Component> storage = componentStorages.get(i);
      if (storage.getComponentClass() == componentClass)
        return (ComponentStorage<T>) storage;
    }
    return null;
  }

  public int createEntity() {
    int entity;
    if (!freeEntities.isEmpty()) {
      entity = freeEntities.pop();
    } else {
      entity = nextEntity++;
    }

    validEntities.set(entity);
    return entity;
  }

  public void setEntityToDelete(int entityId) {
    toDeleteEntities.add(entityId);
  }

  private void deleteEntities() {
    for (int i = 0; i < toDeleteEntities.size; i++)
      this.deleteEntity(toDeleteEntities.get(i));
    toDeleteEntities.clear();
  }

  private void deleteFixtures() {
    toDeleteFixtures.forEach(fixture -> fixture.getBody().destroyFixture(fixture));
    toDeleteFixtures.clear();
  }

  private void deleteEntity(int entityId) {
    if (!validEntities.get(entityId)) {
      return;
    }
    freeEntities.add(entityId);
    validEntities.clear(entityId);
    for (ComponentStorage<? extends Component> componentStorage : componentStorages) {
      if (componentStorage.getComponentClass() == PhysicalBodyComponent.class
          && componentStorage.hasComponent(entityId)) {
        Body body = ((PhysicalBodyComponent) componentStorage.getByEntity(entityId)).body;
        physicalWorld.destroyBody(body);
      }
      componentStorage.remove(entityId);
    }
  }

  public boolean entityExists(int entity) {
    if (entity >= nextEntity) {
      return false;
    }
    return validEntities.get(entity);
  }

  public void setSceneScript(SceneScript script) {
    if (sceneScript != null && sceneScript instanceof InputListener listener) {
      inputAdapter.removeListener(listener);
    }
    if (script instanceof InputListener listener) {
      inputAdapter.addListener(listener);
    }
    script.setOwners(engine, this);
    sceneScript = script;
  }

  public void setActiveCamera(int entityId) {
    CameraComponent component = getComponentStorage(CameraComponent.class).getByEntity(entityId);
    if (component != null) {
      this.activeCamera = component.camera;
    }
  }

  public void setTileMap(TileMapData tileMap, TileSystem tileSystem, float cellX, float cellY) {
    if (tileMap != null && tileSystem != null) {
      this.tileSystem = tileSystem;
      this.tileMap = tileMap;
      this.tileTransformX = cellX * RoomGeometry.CELL_WIDTH;
      this.tileTransformY = cellY * RoomGeometry.CELL_HEIGHT;
    }
  }

  public void setAttackCategories(short... categories) {
    short mask = 0;
    for (short category : categories) {
      mask |= category;
    }
    collisionDispatcher.setAttackMask(mask);
  }

  public void setBodyCategories(short... categories) {
    short mask = 0;
    for (short category : categories) {
      mask |= category;
    }
    collisionDispatcher.setBodyMask(mask);
  }

  public void setAmbientLight(Color light) {
    rayHandler.setAmbientLight(light);
  }

  public boolean rayCastCategory(Vector2 start, Vector2 end, short... categories) {
    AtomicBoolean detected = new AtomicBoolean(false);
    physicalWorld.rayCast((fixture, point, normal, fraction) -> {
      if (FixtureCategory.isCategory(fixture.getFilterData().categoryBits, categories)) {
        detected.set(true);
        return 0;
      } else {
        return -1;
      }
    }, start, end);
    return detected.get();
  }

  public void startScripts() {
    ComponentStorage<ScriptComponent> scriptsStorage = getComponentStorage(ScriptComponent.class);
    for (int i = 0; i < scriptsStorage.size(); i++) {
      scriptsStorage.getByIndex(i).script.onStart();
    }
  }

  public void update(float delta) {
    if (sceneScript != null) {
      sceneScript.update(delta);
    }

    if (!pendingScripts.isEmpty()) {
      pendingScripts.forEach(EntityScript::onStart);
      pendingScripts.clear();
    }

    ComponentStorage<ScriptComponent> scriptsStorage = getComponentStorage(ScriptComponent.class);
    for (int i = 0; i < scriptsStorage.size(); i++) {
      scriptsStorage.getByIndex(i).script.update(delta);
    }

    prePhysicsSystems.forEach(s -> s.update(delta));

    bodySyncSystem.update(delta);
    physicalWorld.step(delta, 6, 2);

    combatSystem.update(delta);
    healthSystem.update(delta);
    movementSystem.update(delta);

    postPhysicsSystems.forEach(s -> s.update(delta));

    animationSystem.update(delta);

    gui.update(delta);

    deleteEntities();
    deleteFixtures();
  }

  public void resize(int width, int height) {
    gui.resize(width, height);
    activeCamera.viewportWidth = (float) width / height * activeCamera.viewportHeight;
    activeCamera.update();
  }

  @Override
  public void dispose() {
    if (sceneScript != null && sceneScript instanceof InputListener listener) {
      inputAdapter.removeListener(listener);
    }
    ComponentStorage<ScriptComponent> scriptComponents = getComponentStorage(ScriptComponent.class);
    for (int i = 0; i < scriptComponents.size(); i++) {
      ScriptComponent component = scriptComponents.getByIndex(i);
      if (component.script instanceof InputListener listener) {
        inputAdapter.removeListener(listener);
      }
      if (component.script instanceof Disposable disposable) {
        disposable.dispose();
      }
    }
    rayHandler.dispose();
    gui.dispose();
  }
}
