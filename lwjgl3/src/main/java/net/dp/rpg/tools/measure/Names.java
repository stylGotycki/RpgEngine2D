package net.dp.rpg.tools.measure;

import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

public final class Names {
  private Names() {
  }

  public static String capitalized(String constant) {
    return Arrays.stream(constant.toLowerCase(Locale.ROOT).split("_")).filter(word -> !word.isEmpty())
        .map(word -> Character.toUpperCase(word.charAt(0)) + word.substring(1)).collect(Collectors.joining());
  }
}
