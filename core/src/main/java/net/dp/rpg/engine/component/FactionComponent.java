package net.dp.rpg.engine.component;

public class FactionComponent implements Component {
  public AbstractFaction faction;

  public FactionComponent(AbstractFaction faction) {
    this.faction = faction;
  }
}
