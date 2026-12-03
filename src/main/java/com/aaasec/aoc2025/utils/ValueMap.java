package com.aaasec.aoc2025.utils;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Creates a map from input lines, where the first item of each line is the key. The map can be made in two ways.
 *
 * <p>Counting: the value is the number of lines that start with the key. This answers questions such as "which
 * item is the most common".</p>
 * <pre>
 *   Input lines:  57, 43, 57, 76, 57
 *   new ValueMap&lt;&gt;(input, true, Integer.class, Integer.class).getMap();   // {57=3, 43=1, 76=1}
 * </pre>
 *
 * <p>Lookup: the value is the rest of the line after the key. This turns input such as "name value" into a table
 * where the value can be found by name.</p>
 * <pre>
 *   Input lines:  "anna 31", "bo 7"
 *   new ValueMap&lt;&gt;(input, false, String.class, Integer.class).getMap();   // {anna=31, bo=7}
 * </pre>
 *
 * <p>The two classes passed to the constructor decide the type of the keys and the values. The text from the input
 * is converted to these classes, so that numbers are compared and sorted as numbers. The entries can be taken out
 * in sorted order with {@link #sortedEntries(boolean)}.</p>
 *
 * @param <L> the class of the keys
 * @param <T> the class of the values
 */
public class ValueMap <L extends Comparable<L>, T extends Comparable<T>> {

  /** The map, with the keys in the order they first appear in the input */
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

  /**
   * Provides the map.
   *
   * @return the map, with the keys in the order they first appear in the input
   */
  public Map<L, T> getMap() {
    return values;
  }

  /**
   * Provides the entries of the map in sorted order, lowest first. Take entries from the start of the list for the
   * lowest and from the end of the list for the highest:
   * <pre>
   *   List&lt;Map.Entry&lt;Integer, Integer&gt;&gt; sorted = valueMap.sortedEntries(false);
   *   Integer leastCommon = sorted.get(0).getKey();
   *   Integer mostCommon = sorted.get(sorted.size() - 1).getKey();
   * </pre>
   *
   * <p>Numbers are sorted by size and text is sorted alphabetically. Note that numbers stored as text are sorted
   * as text, so that "10" comes before "9". Entries that are equal keep the order they have in the input.</p>
   *
   * @param key true to sort the entries by key, false to sort the entries by value
   * @return a new list with all entries of the map in sorted order
   */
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
