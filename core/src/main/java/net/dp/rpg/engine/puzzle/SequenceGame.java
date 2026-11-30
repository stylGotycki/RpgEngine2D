package net.dp.rpg.engine.puzzle;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class SequenceGame {
  private final int plates;

  private final int length;

  private final List<Integer> sequence = new ArrayList<>();

  private int position;

  private boolean solved;

  public SequenceGame(int plates, int length) {
    this.plates = plates;
    this.length = length;
  }

  public List<Integer> start(Random random) {
    sequence.clear();
    position = 0;

    int previous = -1;
    for (int i = 0; i < length; i++) {
      int plate;
      do {
        plate = random.nextInt(plates);
      } while (plate == previous);
      sequence.add(plate);
      previous = plate;
    }

    return List.copyOf(sequence);
  }

  public boolean isRunning() {
    return !sequence.isEmpty() && !solved;
  }

  public SequenceResult step(int plate) {
    if (!isRunning()) {
      return SequenceResult.IGNORED;
    }
    if (sequence.get(position) != plate) {
      sequence.clear();
      return SequenceResult.WRONG;
    }

    position++;
    if (position == sequence.size()) {
      solved = true;
      return SequenceResult.SOLVED;
    }

    return SequenceResult.CORRECT;
  }

  public boolean isSolved() {
    return solved;
  }

  public int plates() {
    return plates;
  }

  public int progress() {
    return position;
  }

  public int length() {
    return length;
  }
}
