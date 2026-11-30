package net.dp.rpg.engine.interior.corpus;

import java.util.List;

public record CorpusScanResult(CorpusSample sample, List<CorpusIssue> issues) {
  public CorpusScanResult {
    issues = List.copyOf(issues);
  }

  public boolean accepted() {
    return sample != null;
  }
}
