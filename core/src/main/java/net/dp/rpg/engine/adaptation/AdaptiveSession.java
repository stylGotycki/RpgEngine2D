package net.dp.rpg.engine.adaptation;

import java.util.ArrayList;
import java.util.List;
import net.dp.rpg.engine.floor.archetype.FloorArchetype;

public final class AdaptiveSession {
  public static final double DEFAULT_BLEND = 0.5;

  public static final int FLOORS = 4;

  private final FloorArchetype archetype;

  private final double blend;

  private final ProfileEstimator estimator = new ProfileEstimator();

  private final AdaptationPolicy policy = new AdaptationPolicy();

  private final List<FloorReport> reports = new ArrayList<>();

  private PlayerProfile profile = PlayerProfile.NEUTRAL;

  private Adaptation current;

  public AdaptiveSession(FloorArchetype archetype) {
    this(archetype, DEFAULT_BLEND);
  }

  public AdaptiveSession(FloorArchetype archetype, double blend) {
    if (blend < 0 || blend > 1) {
      throw new IllegalArgumentException("blend must be within 0..1, got " + blend);
    }

    this.archetype = archetype;
    this.blend = blend;
    this.current = policy.adapt(profile, archetype, 1);
  }

  public FloorArchetype archetype() {
    return archetype;
  }

  public PlayerProfile profile() {
    return profile;
  }

  public Adaptation current() {
    return current;
  }

  public int floor() {
    return reports.size() + 1;
  }

  public List<FloorReport> reports() {
    return List.copyOf(reports);
  }

  public boolean finished() {
    return reports.size() >= FLOORS;
  }

  public PlayerProfile estimate(FloorMetrics metrics) {
    return estimator.estimate(metrics);
  }

  public FloorReport finishFloor(long seed, FloorMetrics metrics) {
    PlayerProfile measured = estimator.estimate(metrics);
    PlayerProfile before = profile;

    profile = profile.blend(measured, blend);
    current = policy.adapt(profile, archetype, floor() + 1);

    FloorReport report = new FloorReport(floor(), seed, metrics, measured, before, profile, current);
    reports.add(report);
    return report;
  }
}
