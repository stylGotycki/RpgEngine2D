package net.dp.rpg.game.hud;

import com.badlogic.gdx.scenes.scene2d.ui.ProgressBar;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import net.dp.rpg.engine.event.GameEvent;
import net.dp.rpg.engine.event.GameEventListener;
import net.dp.rpg.game.UiConfig;
import net.dp.rpg.game.event.PlayerHealthChangeEvent;

public class HealthBar extends ProgressBar {
  private final float scale = UiConfig.HEALTH_BAR_SCALE;
  private boolean knobBeforeDisable = false;
  private int width = 100;

  public HealthBar(float max, Skin skin, String style) {
    super(0, max, 1, false, skin, style);
    setWidth(width);
  }

  public void update(float value) {
    if (value <= 1) {
      knobBeforeDisable = true;
    } else {
      knobBeforeDisable = false;
    }
    this.setValue(value);
  }

  public void setMax(float max) {
    setRange(0, max);
  }

  public void setWidth(int width) {
    this.width = width;
    getBackgroundDrawable().setMinHeight(8 * scale);
    getKnobBeforeDrawable().setMinHeight(6 * scale);
    getBackgroundDrawable().setMinWidth(width+2 * scale);
    getKnobBeforeDrawable().setMinWidth(width);
    setWidth(width+2 * scale);
    setStepSize(getMaxValue()*scale/width);
    layout();
  }


  @Override
  protected Drawable getKnobBeforeDrawable() {
    if (knobBeforeDisable) {
      return null;
    }
    return super.getKnobBeforeDrawable();
  }

  @Override
  public float getPrefWidth() {
    return (width+2) * scale;
  }

  @Override
  public float getPrefHeight() {
    return 8 * scale;
  }

  @Override
  public void layout() {
    setWidth((getMaxValue() + 2) * scale);
    float maxWidth = 102 * scale;
    if (getWidth() > maxWidth) {
      setWidth(maxWidth - (maxWidth % scale));
      setStepSize(getMaxValue() / (getWidth() / 8 - 2));
    }
    update(getValue());
  }
}
