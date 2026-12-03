package com.aaasec.aoc2025.utils;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * Examples of how to use the functions of {@link Helper} that read input and take lists apart:
 * numbers, unsignedNumbers, blocks, chunk, slidingWindow and getCharacterArray.
 */
@Slf4j
class HelperInputExamplesTest {

  /**
   * How to take the numbers out of lines of text without writing a parser for the text.
   *
   * <p>Problem: Each line describes a robot with a number, a position (x, y) and a speed. What is the sum of the
   * x positions of all robots that have a speed above 2?</p>
   */
  @Test
  void takeNumbersOutOfText() {
    List<String> input = List.of(
        "Robot 7 starts at 12,-4 with speed 3",
        "Robot 8 starts at -30,5 with speed 1",
        "Robot 12 starts at 9,0 with speed 6"
    );

    long sumOfX = 0;
    for (String line : input) {
      // All text between the numbers is ignored. The numbers come in the order they appear in the line.
      List<Long> numbers = Helper.numbers(line);
      log.info("The numbers in \"{}\" are {}", line, numbers);

      long x = numbers.get(1);
      long speed = numbers.get(3);
      if (speed > 2) {
        sumOfX += x;
      }
    }
    log.info("Sum of x for robots with speed above 2: {}", sumOfX);
    Assertions.assertEquals(21, sumOfX);

    // A minus sign directly in front of a number makes the number negative
    Assertions.assertEquals(List.of(7L, 12L, -4L, 3L), Helper.numbers(input.get(0)));
  }

  /**
   * The difference between numbers and unsignedNumbers, which matters when the input uses the minus sign as a
   * separator.
   */
  @Test
  void signedAndUnsignedNumbers() {
    String ranges = "3-5,10-12";

    // numbers reads the minus sign as part of the number that follows it, which is wrong for this input
    List<Long> signed = Helper.numbers(ranges);
    // unsignedNumbers treats everything that is not a digit as a separator
    List<Long> unsigned = Helper.unsignedNumbers(ranges);
    log.info("\"{}\" with numbers: {} and with unsignedNumbers: {}", ranges, signed, unsigned);

    Assertions.assertEquals(List.of(3L, -5L, 10L, -12L), signed);
    Assertions.assertEquals(List.of(3L, 5L, 10L, 12L), unsigned);

    // A line without numbers gives an empty list
    Assertions.assertTrue(Helper.numbers("no numbers here").isEmpty());
  }

  /**
   * How to split input that comes in sections separated by blank lines.
   *
   * <p>Problem: The input lists the weights of the parcels in each van, with a blank line between the vans. Which
   * van carries the most weight, and how much?</p>
   */
  @Test
  void splitInputAtBlankLines() {
    List<String> input = List.of(
        "1000",
        "2000",
        "",
        "4000",
        "",
        "500",
        "600",
        "700",
        ""
    );

    // Each block is the lines of one van. The blank lines are not part of the blocks.
    List<List<String>> vans = Helper.blocks(input);
    log.info("The input holds {} blocks: {}", vans.size(), vans);
    Assertions.assertEquals(3, vans.size());

    long heaviestLoad = 0;
    int heaviestVan = -1;
    for (int van = 0; van < vans.size(); van++) {
      long load = 0;
      for (String line : vans.get(van)) {
        load += Long.parseLong(line);
      }
      log.info("Van {} carries {}", van, load);
      if (load > heaviestLoad) {
        heaviestLoad = load;
        heaviestVan = van;
      }
    }
    log.info("Van {} carries the most: {}", heaviestVan, heaviestLoad);
    Assertions.assertEquals(1, heaviestVan);
    Assertions.assertEquals(4000, heaviestLoad);
  }

  /**
   * How to split a list into groups of a fixed size.
   *
   * <p>Problem: The elves stand in groups of three, and the input holds one line for each elf in the order they
   * stand. Each line lists the items in the bag of the elf as letters. Which item is carried by all three elves of
   * each group?</p>
   */
  @Test
  void splitListIntoGroupsOfFixedSize() {
    List<String> input = List.of(
        "abcx",
        "xyz",
        "kxm",
        "pqr",
        "rst",
        "uvr"
    );

    // Groups of 3 lines: lines 0 to 2 are the first group and lines 3 to 5 are the second group
    List<List<String>> groups = Helper.chunk(input, 3);
    log.info("The groups: {}", groups);
    Assertions.assertEquals(2, groups.size());

    List<String> commonItems = new ArrayList<>();
    for (List<String> group : groups) {
      // Try every item of the first elf and see if the other two elves carry it
      for (char item : group.get(0).toCharArray()) {
        if (group.get(1).indexOf(item) >= 0 && group.get(2).indexOf(item) >= 0) {
          commonItems.add(String.valueOf(item));
        }
      }
    }
    log.info("The item carried by all elves of each group: {}", commonItems);
    Assertions.assertEquals(List.of("x", "r"), commonItems);

    // A list that can not be split evenly is an error, since it means the input is not what you expected
    Assertions.assertThrows(IllegalArgumentException.class, () -> Helper.chunk(input, 4));
  }

  /**
   * How to compare each item of a list with the items that follow it.
   *
   * <p>Problem: The input is a series of depth measurements. How many measurements are deeper than the measurement
   * before? To reduce noise, also answer how many sums of three measurements in a row are larger than the sum
   * before.</p>
   */
  @Test
  void compareWithFollowingItems() {
    List<Long> depths = List.of(150L, 155L, 152L, 160L, 171L, 170L, 180L);

    // Windows of size 2 are all pairs of measurements that follow each other
    List<List<Long>> pairs = Helper.slidingWindow(depths, 2);
    log.info("Pairs: {}", pairs);
    int increases = 0;
    for (List<Long> pair : pairs) {
      if (pair.get(1) > pair.get(0)) {
        increases++;
      }
    }
    log.info("Measurements deeper than the one before: {}", increases);
    Assertions.assertEquals(6, pairs.size());
    Assertions.assertEquals(4, increases);

    // Windows of size 3 give the measurements to add up
    List<Long> sums = new ArrayList<>();
    for (List<Long> window : Helper.slidingWindow(depths, 3)) {
      sums.add(window.get(0) + window.get(1) + window.get(2));
    }
    log.info("Sums of three in a row: {}", sums);

    // The sums can be compared in the same way, with windows of size 2 over the sums
    int sumIncreases = 0;
    for (List<Long> pair : Helper.slidingWindow(sums, 2)) {
      if (pair.get(1) > pair.get(0)) {
        sumIncreases++;
      }
    }
    log.info("Sums larger than the sum before: {}", sumIncreases);
    Assertions.assertEquals(List.of(457L, 467L, 483L, 501L, 521L), sums);
    Assertions.assertEquals(4, sumIncreases);
  }

  /**
   * How to sort the characters of a text in an order of your own choice.
   *
   * <p>Problem: A hand of cards is written with one letter for each card, where the cards rank A, K, Q, J, T from
   * the highest to the lowest. Sort the cards of the hand with the highest card first.</p>
   */
  @Test
  void sortCharactersInOwnOrder() {
    String hand = "TQAJKQ";

    // The order is written as a text. A character that comes earlier in the text is sorted before a character
    // that comes later.
    String order = "AKQJT";

    // Sorting with an order of your own needs Character objects, which a plain char array does not hold
    Character[] cards = Helper.getCharacterArray(hand);
    Arrays.sort(cards, Comparator.comparingInt(order::indexOf));

    // Put the sorted characters together to a text again
    StringBuilder sorted = new StringBuilder();
    for (Character card : cards) {
      sorted.append(card);
    }
    log.info("The hand {} sorted with the highest card first: {}", hand, sorted);
    Assertions.assertEquals("AKQQJT", sorted.toString());
  }

}
