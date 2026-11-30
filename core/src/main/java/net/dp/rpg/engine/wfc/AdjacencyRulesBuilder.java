package net.dp.rpg.engine.wfc;

import java.util.Arrays;
import net.dp.rpg.engine.tile.room.Direction;

public final class AdjacencyRulesBuilder {
  private final int tokenCount;

  private final int words;

  private final long[] compatible;

  AdjacencyRulesBuilder(int tokenCount) {
    if (tokenCount <= 0) {
      throw new IllegalArgumentException("Token count must be greater than zero: " + tokenCount);
    }

    this.tokenCount = tokenCount;
    this.words = TokenSet.wordCount(tokenCount);
    this.compatible = new long[AdjacencyRules.DIRECTIONS * tokenCount * words];
  }

  public AdjacencyRulesBuilder allow(int token, Direction direction, int neighbour) {
    TokenSet.requireToken(tokenCount, token);
    TokenSet.requireToken(tokenCount, neighbour);

    set(token, direction.ordinal(), neighbour);
    set(neighbour, direction.opposite().ordinal(), token);

    return this;
  }

  public AdjacencyRulesBuilder allowEverywhere(int token, int neighbour) {
    Arrays.stream(Direction.values()).forEach(direction -> allow(token, direction, neighbour));

    return this;
  }

  public AdjacencyRules build() {
    return new AdjacencyRules(tokenCount, compatible.clone());
  }

  private void set(int token, int direction, int neighbour) {
    compatible[(direction * tokenCount + token) * words + (neighbour >>> 6)] |= 1L << neighbour;
  }
}
