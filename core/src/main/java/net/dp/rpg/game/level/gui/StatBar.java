package net.dp.rpg.game.level.gui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;

final class StatBar extends Actor {
  private static final Color BACKGROUND = new Color(0f, 0f, 0f, 0.6f);

  private final TextureRegion pixel;

  private final Color colour;

  float fraction;

  StatBar(TextureRegion pixel, Color colour) {
    this.pixel = pixel;
    this.colour = colour;
  }

  @Override
  public void draw(Batch batch, float parentAlpha) {
    Color previous = batch.getColor().cpy();

    batch.setColor(BACKGROUND.r, BACKGROUND.g, BACKGROUND.b, BACKGROUND.a * parentAlpha);
    batch.draw(pixel, getX(), getY(), getWidth(), getHeight());
    batch.setColor(colour.r, colour.g, colour.b, colour.a * parentAlpha);
    batch.draw(pixel, getX() + 1, getY() + 1, (getWidth() - 2) * fraction, getHeight() - 2);
    batch.setColor(previous);
  }
}
