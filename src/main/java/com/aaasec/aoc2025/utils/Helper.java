package com.aaasec.aoc2025.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Collection of small general purpose helper functions for solving puzzles.
 */
public class Helper {

  private static final Pattern SIGNED_NUMBER = Pattern.compile("-?\\d+");
  private static final Pattern UNSIGNED_NUMBER = Pattern.compile("\\d+");

  private Helper() {
  }

  /**
   * Extracts all integers found in a string, ignoring all text between them. A minus sign directly in front of
   * a number makes it negative. Note that this means that "3-5" gives 3 and -5. Use {@link #unsignedNumbers(String)}
   * for input where '-' is used as a separator.
   *
   * @param text the text to extract numbers from
   * @return the numbers in the order they appear
   */
  public static List<Long> numbers(final String text) {
    return extract(SIGNED_NUMBER, text);
  }

  /**
   * Extracts all integers found in a string, treating every non digit character as a separator.
   * This means that "3-5" gives 3 and 5.
   *
   * @param text the text to extract numbers from
   * @return the numbers in the order they appear
   */
  public static List<Long> unsignedNumbers(final String text) {
    return extract(UNSIGNED_NUMBER, text);
  }

  private static List<Long> extract(final Pattern pattern, final String text) {
    List<Long> numbers = new ArrayList<>();
    Matcher matcher = pattern.matcher(text);
    while (matcher.find()) {
      numbers.add(Long.parseLong(matcher.group()));
    }
    return numbers;
  }

}
