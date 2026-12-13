package net.dp.rpg.tools.measure;

import java.util.List;
import java.util.stream.IntStream;

public record Summary(int n, double mean, double sd, double ci95, double min, double max) {
  private static final double Z95 = 1.96;

  public static Summary of(List<Double> values) {
    int n = values.size();

    if (n == 0) {
      return new Summary(0, Double.NaN, Double.NaN, Double.NaN, Double.NaN, Double.NaN);
    }

    double mean = values.stream().mapToDouble(Double::doubleValue).average().orElse(Double.NaN);
    double squares = values.stream().mapToDouble(value -> (value - mean) * (value - mean)).sum();
    double sd = n > 1 ? Math.sqrt(squares / (n - 1)) : 0;
    double min = values.stream().mapToDouble(Double::doubleValue).min().orElse(Double.NaN);
    double max = values.stream().mapToDouble(Double::doubleValue).max().orElse(Double.NaN);

    return new Summary(n, mean, sd, Z95 * sd / Math.sqrt(n), min, max);
  }

  public static double percentile(List<Double> values, double fraction) {
    if (values.isEmpty()) {
      return Double.NaN;
    }

    List<Double> sorted = values.stream().sorted().toList();
    double position = Math.max(0, Math.min(1, fraction)) * (sorted.size() - 1);
    int below = (int) Math.floor(position);
    int above = (int) Math.ceil(position);

    return sorted.get(below) + (sorted.get(above) - sorted.get(below)) * (position - below);
  }

  public static double cohenD(Summary low, Summary high) {
    double pooled = Math.sqrt(((low.n - 1) * low.sd * low.sd + (high.n - 1) * high.sd * high.sd)
        / Math.max(1, low.n + high.n - 2));

    return pooled == 0 ? Double.NaN : (high.mean - low.mean) / pooled;
  }

  public static double pearson(List<Double> xs, List<Double> ys) {
    if (xs.size() != ys.size() || xs.size() < 2) {
      throw new IllegalArgumentException("Correlation needs two equal series of at least two values");
    }

    double meanX = xs.stream().mapToDouble(Double::doubleValue).average().orElse(0);
    double meanY = ys.stream().mapToDouble(Double::doubleValue).average().orElse(0);
    double covariance = IntStream.range(0, xs.size()).mapToDouble(i -> (xs.get(i) - meanX) * (ys.get(i) - meanY))
        .sum();
    double spreadX = xs.stream().mapToDouble(x -> (x - meanX) * (x - meanX)).sum();
    double spreadY = ys.stream().mapToDouble(y -> (y - meanY) * (y - meanY)).sum();

    return spreadX == 0 || spreadY == 0 ? Double.NaN : covariance / Math.sqrt(spreadX * spreadY);
  }
}
