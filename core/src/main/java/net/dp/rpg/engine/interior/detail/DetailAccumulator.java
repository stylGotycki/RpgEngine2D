package net.dp.rpg.engine.interior.detail;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class DetailAccumulator {
  private final Map<Integer, long[]> occurrences = new LinkedHashMap<>();

  private int minSpacingSoFar = Integer.MAX_VALUE;

  void record(int groundClass, int bucket) {
    occurrences.computeIfAbsent(groundClass, ignored -> new long[DetailLearner.buckets()])[bucket]++;
  }

  void recordSpacing(List<int[]> positionsInOneSample) {
    if (positionsInOneSample.size() < 2) {
      return;
    }

    int sampleMin = Integer.MAX_VALUE;

    for (int i = 0; i < positionsInOneSample.size(); i++) {
      for (int j = i + 1; j < positionsInOneSample.size(); j++) {
        int[] a = positionsInOneSample.get(i);
        int[] b = positionsInOneSample.get(j);
        int distance = Math.max(Math.abs(a[0] - b[0]), Math.abs(a[1] - b[1]));

        sampleMin = Math.min(sampleMin, distance);
      }
    }

    minSpacingSoFar = Math.min(minSpacingSoFar, sampleMin);
  }

  DetailStatistics toStatistics(int detailId, Map<Integer, long[]> tilesByGround) {
    Map<Integer, double[]> chanceByGround = new LinkedHashMap<>();

    occurrences.forEach((groundClass, counts) -> {
      long[] tiles = tilesByGround.get(groundClass);
      double[] chances = new double[DetailLearner.buckets()];

      for (int bucket = 0; bucket < chances.length; bucket++) {
        chances[bucket] = tiles[bucket] > 0 ? (double) counts[bucket] / tiles[bucket] : 0.0;
      }

      chanceByGround.put(groundClass, chances);
    });

    int minSpacing = minSpacingSoFar == Integer.MAX_VALUE ? 0 : minSpacingSoFar;

    return new DetailStatistics(detailId, chanceByGround, minSpacing);
  }
}
