package net.dp.rpg.engine.floor.settings;

public record BranchSettings(double chaining, double deadEndMinibosses) {
  public static final BranchSettings NONE = new BranchSettings(0, 0);

  public BranchSettings {
    if (chaining < 0 || chaining > 1 || deadEndMinibosses < 0 || deadEndMinibosses > 1) {
      throw new IllegalArgumentException(
          "Branch chances must be within 0..1, got " + chaining + ", " + deadEndMinibosses);
    }
  }
}
