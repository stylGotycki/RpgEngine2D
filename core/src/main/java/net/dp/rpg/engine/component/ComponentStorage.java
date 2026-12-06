package net.dp.rpg.engine.component;

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.IntArray;
import com.badlogic.gdx.utils.IntIntMap;
import lombok.Getter;

public class ComponentStorage<T extends Component> {
  @Getter
  private final Class<T> componentClass;
  private final Array<T> components = new Array<>();
  private final IntArray entities = new IntArray();
  private final IntIntMap entityToComponentIndex = new IntIntMap();

  public ComponentStorage(Class<T> componentClass) {
    this.componentClass = componentClass;
  }

  public int size() {
    return components.size;
  }

  public T getByIndex(int index) {
    if (components.size > index) {
      return components.get(index);
    } else {
      return null;
    }
  }

  public T getByEntity(int entityId) {
    int index = entityToComponentIndex.get(entityId, -1);
    return index == -1 ? null : components.get(index);
  }

  public int getEntity(int index) {
    return entities.get(index);
  }

  public boolean hasComponent(int entityId) {
    return entityToComponentIndex.containsKey(entityId);
  }

  public void add(int entityId, T component) {
    if (hasComponent(entityId)) {
      throw new IllegalArgumentException("Entity already has this component");
    }

    components.add(component);
    entities.add(entityId);
    entityToComponentIndex.put(entityId, components.size - 1);
  }

  public void remove(int entityId) {
    int index = entityToComponentIndex.get(entityId, -1);

    if (index == -1) {
      return;
    }

    int last = components.size - 1;

    if (last != index) {
      int lastEntity = entities.peek();
      components.set(index, components.get(last));
      entities.set(index, lastEntity);
      entityToComponentIndex.put(lastEntity, index);
    }
    entityToComponentIndex.remove(entityId, -1);
    components.removeIndex(last);
    entities.removeIndex(last);
  }
}
