package net.dp.rpg.engine.component;

import box2dLight.Light;

public class LightComponent implements Component {
  public Light light;

  public LightComponent(Light light) {
    this.light = light;
  }
}
