package net.dp.rpg.engine.component;

import net.dp.rpg.engine.core.EntityScript;

public class ScriptComponent implements Component {
  public EntityScript script;

  public ScriptComponent(EntityScript script) {
    this.script = script;
  }
}
