package net.dp.rpg.engine.component;

public class FractionComponent implements Component {
  public AbstractFraction fraction;

  public FractionComponent(AbstractFraction fraction) {
    this.fraction = fraction;
  }
}
