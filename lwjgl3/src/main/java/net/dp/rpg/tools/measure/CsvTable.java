package net.dp.rpg.tools.measure;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class CsvTable {
  private static final int DECIMALS = 6;

  private final List<String> header;

  private final List<String> lines = new ArrayList<>();

  public CsvTable(List<String> header) {
    if (header.isEmpty()) {
      throw new IllegalArgumentException("A table needs at least one column");
    }

    this.header = List.copyOf(header);
  }

  public void add(List<?> cells) {
    if (cells.size() != header.size()) {
      throw new IllegalArgumentException("Row has %d cells, header has %d".formatted(cells.size(), header.size()));
    }

    lines.add(cells.stream().map(CsvTable::cell).collect(Collectors.joining(",")));
  }

  public int rows() {
    return lines.size();
  }

  public Path write(Path file) {
    try {
      if (file.getParent() != null) {
        Files.createDirectories(file.getParent());
      }

      Files.write(file, Stream.concat(Stream.of(String.join(",", header)), lines.stream()).toList(),
          StandardCharsets.UTF_8);
      return file;
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write " + file.toAbsolutePath(), e);
    }
  }

  private static String cell(Object value) {
    return switch (value) {
      case null -> "";
      case Double number when !Double.isFinite(number) -> "";
      case Double number -> BigDecimal.valueOf(number).setScale(DECIMALS, RoundingMode.HALF_UP).stripTrailingZeros()
          .toPlainString();
      case String text when text.contains(",") || text.contains("\"") -> "\"" + text.replace("\"", "\"\"") + "\"";
      default -> value.toString();
    };
  }
}
