package net.dp.rpg.engine.floor.type.policy;

import java.util.Random;

public record Expected(double count) implements TypePolicy {
  public Expected {
    if (!Double.isFinite(count) || count < 0) {
      throw new IllegalArgumentException("count must be zero or more, got " + count);
    }
  }

  public int roll(Random random) {
    int whole = (int) Math.floor(count);
    double fraction = count - whole;

    return whole + (fraction > 0 && random.nextDouble() < fraction ? 1 : 0);
  }
}
