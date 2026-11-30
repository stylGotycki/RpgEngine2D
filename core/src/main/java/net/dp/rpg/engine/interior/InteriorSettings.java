package net.dp.rpg.engine.interior;

public record InteriorSettings(int wfcAttempts, int roomAttempts) {
  public static final InteriorSettings DEFAULTS = new InteriorSettings(30, 4);

  public InteriorSettings {
    if (wfcAttempts <= 0 || roomAttempts <= 0) {
      throw new IllegalArgumentException("Attempt limits must be greater than zero");
    }
  }
}
