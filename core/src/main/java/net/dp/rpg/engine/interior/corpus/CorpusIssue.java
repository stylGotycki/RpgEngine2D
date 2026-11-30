package net.dp.rpg.engine.interior.corpus;

import java.util.List;

public record CorpusIssue(IssueSeverity severity, String source, int x, int y, String message) {
  private static final int LISTED_ERRORS = 20;

  public static CorpusIssue error(String source, String message) {
    return new CorpusIssue(IssueSeverity.ERROR, source, -1, -1, message);
  }

  public static CorpusIssue errorAt(String source, int x, int y, String message) {
    return new CorpusIssue(IssueSeverity.ERROR, source, x, y, message);
  }

  public static CorpusIssue warning(String source, String message) {
    return new CorpusIssue(IssueSeverity.WARNING, source, -1, -1, message);
  }

  public static CorpusIssue warningAt(String source, int x, int y, String message) {
    return new CorpusIssue(IssueSeverity.WARNING, source, x, y, message);
  }

  public boolean isError() {
    return severity == IssueSeverity.ERROR;
  }

  @Override
  public String toString() {
    String position = x < 0 ? "" : " (%d,%d)".formatted(x, y);

    return "%s %s%s: %s".formatted(severity, source, position, message);
  }

  public static String describeErrors(String motif, List<CorpusIssue> issues) {
    List<CorpusIssue> errors = issues.stream().filter(CorpusIssue::isError).toList();
    StringBuilder message = new StringBuilder("Room corpus '%s' has %d error(s):".formatted(motif, errors.size()));

    errors.stream().limit(LISTED_ERRORS)
        .forEach(issue -> message.append(System.lineSeparator()).append("  ").append(issue));

    if (errors.size() > LISTED_ERRORS) {
      message.append(System.lineSeparator()).append("  ... and %d more".formatted(errors.size() - LISTED_ERRORS));
    }

    return message.toString();
  }
}
