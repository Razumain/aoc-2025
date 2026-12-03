package com.aaasec.aoc2025.utils;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

/**
 * Examples of how to use {@link ValueMap} to turn input lines into a map, either by counting how often each key
 * appears or by using the rest of each line as the value.
 */
@Slf4j
class ValueMapExamplesTest {

  /**
   * How to count how many times each item appears, and find the most and the least common items.
   *
   * <p>Problem: Each line is the number of a part that was delivered. Which part was delivered the most times
   * and which part the fewest times? What is the product of the numbers of the two most common parts?</p>
   */
  @Test
  void countAndFindMostCommon() {
    List<String> input = List.of("57", "43", "57", "76", "43", "57", "12", "76", "57", "43");

    // true = count. The key is the part number and the value is the number of lines holding that part number.
    // The two classes state that both the keys and the counts are to be whole numbers.
    ValueMap<Integer, Integer> valueMap = new ValueMap<>(input, true, Integer.class, Integer.class);

    // The map keeps the keys in the order they first appear in the input
    Map<Integer, Integer> counts = valueMap.getMap();
    log.info("Counts in the order of the input: {}", counts);
    int countOf57 = counts.get(57);
    Assertions.assertEquals(4, countOf57);
    Assertions.assertEquals("{57=4, 43=3, 76=2, 12=1}", counts.toString());

    // false = sort by value, which here is the count. The lowest count comes first.
    List<Map.Entry<Integer, Integer>> sorted = valueMap.sortedEntries(false);
    log.info("Entries sorted by count: {}", sorted);

    // The least common is the first entry and the most common is the last entry
    Map.Entry<Integer, Integer> leastCommon = sorted.get(0);
    Map.Entry<Integer, Integer> mostCommon = sorted.get(sorted.size() - 1);
    Map.Entry<Integer, Integer> secondMostCommon = sorted.get(sorted.size() - 2);
    log.info("Least common is part {} delivered {} times. Most common is part {} delivered {} times",
        leastCommon.getKey(), leastCommon.getValue(), mostCommon.getKey(), mostCommon.getValue());

    int leastCommonPart = leastCommon.getKey();
    int mostCommonPart = mostCommon.getKey();
    Assertions.assertEquals(12, leastCommonPart);
    Assertions.assertEquals(57, mostCommonPart);

    // Use long for products, since multiplying several numbers quickly gets too big for int
    long product = (long) mostCommon.getKey() * secondMostCommon.getKey();
    log.info("Product of the two most common parts: {}", product);
    Assertions.assertEquals(57 * 43, product);
  }

  /**
   * How to count lines by their first item when the lines hold more than the key.
   *
   * <p>Problem: Each line is an order to a robot: a direction and a number of steps. Which direction is the robot
   * ordered to go in the most times?</p>
   */
  @Test
  void countByFirstItemOfLine() {
    List<String> input = List.of("north 5", "south 2", "north 7", "east 1", "north 1", "east 4");

    // Only the first item of each line is used as key when counting. The rest of the line is ignored.
    ValueMap<String, Integer> valueMap = new ValueMap<>(input, true, String.class, Integer.class);
    log.info("Number of orders in each direction: {}", valueMap.getMap());

    List<Map.Entry<String, Integer>> sorted = valueMap.sortedEntries(false);
    String mostCommonDirection = sorted.get(sorted.size() - 1).getKey();
    log.info("The most common direction is {}", mostCommonDirection);
    Assertions.assertEquals("north", mostCommonDirection);
    Assertions.assertEquals("{north=3, south=1, east=2}", valueMap.getMap().toString());
  }

  /**
   * How to make a lookup table from lines holding a name and a value.
   *
   * <p>Problem: Each line holds the name of a monkey and the number of bananas it has. How many bananas does bo
   * have? Which monkey has the most bananas? List the monkeys in alphabetical order.</p>
   */
  @Test
  void lookupTable() {
    List<String> input = List.of("cia 19", "anna 31", "bo 7");

    // false = do not count. The key is the first item and the value is the rest of the line.
    // The value class Integer makes the rest of the line a number, so that it is sorted as a number.
    ValueMap<String, Integer> valueMap = new ValueMap<>(input, false, String.class, Integer.class);
    Map<String, Integer> bananas = valueMap.getMap();
    log.info("The lookup table: {}", bananas);

    int bananasOfBo = bananas.get("bo");
    log.info("bo has {} bananas", bananasOfBo);
    Assertions.assertEquals(7, bananasOfBo);

    // false = sort by value: the monkey with the most bananas is last
    List<Map.Entry<String, Integer>> byBananas = valueMap.sortedEntries(false);
    log.info("Sorted by bananas: {}", byBananas);
    Assertions.assertEquals("anna", byBananas.get(byBananas.size() - 1).getKey());

    // true = sort by key: text keys are sorted alphabetically
    List<Map.Entry<String, Integer>> byName = valueMap.sortedEntries(true);
    log.info("Sorted by name: {}", byName);
    Assertions.assertEquals("[anna=31, bo=7, cia=19]", byName.toString());
  }

  /**
   * How to keep the rest of the line as text, for lines where more than one item follows the key.
   *
   * <p>Problem: Each line holds the number of a room followed by the numbers of the rooms it has doors to. Which
   * rooms can be reached directly from room 2?</p>
   */
  @Test
  void restOfLineAsText() {
    List<String> input = List.of("1 2,3", "2 1,3,4", "3 1,2", "4 2");

    // The key and the value can be separated by space or comma. Only the first separator is used for splitting,
    // so the value is everything after it, exactly as written.
    ValueMap<Integer, String> valueMap = new ValueMap<>(input, false, Integer.class, String.class);
    log.info("Rooms and their doors as text: {}", valueMap.getMap());
    Assertions.assertEquals("1,3,4", valueMap.getMap().get(2));

    // The text can then be taken apart with the number extractor of Helper
    List<Long> doorsOfRoom2 = Helper.unsignedNumbers(valueMap.getMap().get(2));
    log.info("Room 2 has doors to rooms {}", doorsOfRoom2);
    Assertions.assertEquals(List.of(1L, 3L, 4L), doorsOfRoom2);

    // A value class of Integer does not work here, since "1,3,4" is not one number
    Assertions.assertThrows(NumberFormatException.class,
        () -> new ValueMap<>(input, false, Integer.class, Integer.class));
  }

  /**
   * Why the classes of the key and the value matter when sorting.
   */
  @Test
  void numbersSortAsNumbersAndTextSortsAsText() {
    List<String> input = List.of("10", "9", "100");

    // With Integer keys the entries are sorted by the size of the numbers
    List<Map.Entry<Integer, Integer>> asNumbers =
        new ValueMap<>(input, true, Integer.class, Integer.class).sortedEntries(true);
    log.info("Keys sorted as numbers: {}", asNumbers);
    Assertions.assertEquals("[9=1, 10=1, 100=1]", asNumbers.toString());

    // With String keys the entries are sorted alphabetically, where "10" and "100" come before "9"
    List<Map.Entry<String, Integer>> asText =
        new ValueMap<>(input, true, String.class, Integer.class).sortedEntries(true);
    log.info("Keys sorted as text: {}", asText);
    Assertions.assertEquals("[10=1, 100=1, 9=1]", asText.toString());
  }

  /**
   * What happens when the input is not what you expected.
   */
  @Test
  void duplicateKeysAndBlankLines() {

    // When not counting, a key that appears twice is an error, since one of the two values would be lost.
    // The exception tells you that the input does not work as a lookup table.
    List<String> duplicates = List.of("anna 31", "bo 7", "anna 5");
    IllegalArgumentException exception = Assertions.assertThrows(IllegalArgumentException.class,
        () -> new ValueMap<>(duplicates, false, String.class, Integer.class));
    log.info("The error for a duplicate key: {}", exception.getMessage());

    // Blank lines are ignored, so input with an empty line at the end is not a problem
    List<String> withBlankLines = List.of("anna 31", "", "bo 7", "");
    Map<String, Integer> map = new ValueMap<>(withBlankLines, false, String.class, Integer.class).getMap();
    Assertions.assertEquals(2, map.size());
  }

}
