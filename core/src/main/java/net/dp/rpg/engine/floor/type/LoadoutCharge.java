package net.dp.rpg.engine.floor.type;

public final class LoadoutCharge {
  private final RoomTypeDefinition definition;

  private final boolean mandatory;

  int remaining;

  LoadoutCharge(RoomTypeDefinition definition, int remaining, boolean mandatory) {
    this.definition = definition;
    this.remaining = remaining;
    this.mandatory = mandatory;
  }

  public RoomTypeDefinition definition() {
    return definition;
  }

  public RoomType type() {
    return definition.type();
  }

  public int remaining() {
    return remaining;
  }

  public boolean mandatory() {
    return mandatory;
  }
}
