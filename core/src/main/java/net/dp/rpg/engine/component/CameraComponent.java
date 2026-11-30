package net.dp.rpg.engine.component;

import com.badlogic.gdx.graphics.OrthographicCamera;

public class CameraComponent implements Component {
  public OrthographicCamera camera;

  public CameraComponent(OrthographicCamera camera) {
    this.camera = camera;
  }
}
