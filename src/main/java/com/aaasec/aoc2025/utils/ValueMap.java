package com.aaasec.aoc2025.utils;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Creates a value map of items where the first item in the input row is the key
 */
public class ValueMap <L extends Comparable<L>, T extends Comparable<T>> {

  public Map<L, T> values;

  /**
   * Creates a value map from input lines. The key of each line is the first item of the line, where items are
   * separated by comma and/or whitespace. Blank lines are ignored.
   *
   * @param input the input lines
   * @param count false to use the rest of the line after the key as the value, true to use the number of lines
   *              starting with the key as the value
   * @param keyClass the class of the map keys (String, Integer, Long, Double, BigInteger or Character)
   * @param valueClass the class of the map values (String, Integer, Long, Double, BigInteger or Character)
   */
  public ValueMap(List<String> input, boolean count, Class<L> keyClass, Class<T> valueClass) {

    // Keeps the keys in the order they first appear in the input
    values = new LinkedHashMap<>();
    Map<L, Long> counts = new LinkedHashMap<>();

    for (String line : input) {
      if (line.isBlank()) {
        continue;
      }
      String[] parts = line.trim().split("[,\\s]+", 2);
      L key = convert(parts[0], keyClass);
      if (count) {
        counts.merge(key, 1L, Long::sum);
      }
      else {
        String rest = parts.length > 1 ? parts[1] : "";
        if (values.containsKey(key)) {
          throw new IllegalArgumentException("Duplicate key in input: " + parts[0]);
        }
        values.put(key, convert(rest, valueClass));
      }
    }

    for (Map.Entry<L, Long> entry : counts.entrySet()) {
      values.put(entry.getKey(), convert(String.valueOf(entry.getValue()), valueClass));
    }
  }

  public Map<L, T> getMap() {
    return values;
  }

  public List<Map.Entry<L, T>> sortedEntries(boolean key) {
    List<Map.Entry<L, T>> sortedEntries = new ArrayList<>(values.entrySet());
    if (key) {
      sortedEntries.sort(Map.Entry.comparingByKey());
    }
    else {
      sortedEntries.sort(Map.Entry.comparingByValue());
    }
    return sortedEntries;
  }

  /**
   * Converts a text item to the requested class.
   *
   * @param text the text to convert
   * @param type the class to convert to
   * @return the converted value
   */
  private static <C> C convert(String text, Class<C> type) {
    Object converted;
    if (type == String.class) {
      converted = text;
    }
    else if (type == Integer.class) {
      converted = Integer.valueOf(text);
    }
    else if (type == Long.class) {
      converted = Long.valueOf(text);
    }
    else if (type == Double.class) {
      converted = Double.valueOf(text);
    }
    else if (type == BigInteger.class) {
      converted = new BigInteger(text);
    }
    else if (type == Character.class && text.length() == 1) {
      converted = text.charAt(0);
    }
    else {
      throw new IllegalArgumentException("Cannot convert '" + text + "' to " + type.getSimpleName());
    }
    return type.cast(converted);
  }

}
