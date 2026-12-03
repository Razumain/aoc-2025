package com.aaasec.aoc2025.utils;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Examples of how to use {@link Range} for puzzle input that holds ranges of numbers such as "3-8".
 *
 * <p>See mergeOverlappingRanges() for how to merge a list of overlapping ranges.</p>
 */
@Slf4j
class RangeExamplesTest {

  /**
   * How to create a range and read it.
   */
  @Test
  void createAndRead() {

    // A range can be created from the text in the input or from two numbers
    Range fromText = new Range("3-8");
    Range fromNumbers = new Range(3, 8);
    log.info("Range {} goes from {} to {} and holds {} numbers", fromText, fromText.getMin(), fromText.getMax(),
        fromText.size());

    Assertions.assertEquals(3, fromText.getMin());
    Assertions.assertEquals(8, fromText.getMax());
    Assertions.assertEquals(fromText.toString(), fromNumbers.toString());

    // Both ends are part of the range, so 3-8 is the 6 numbers 3, 4, 5, 6, 7, 8
    Assertions.assertEquals(6, fromText.size());
    Assertions.assertTrue(fromText.contains(3));
    Assertions.assertTrue(fromText.contains(8));
    Assertions.assertFalse(fromText.contains(2));
    Assertions.assertFalse(fromText.contains(9));

    // A range only stores its two ends, so a range holding billions of numbers costs nothing
    Range huge = new Range("1000000000-9000000000");
    log.info("Range {} holds {} numbers", huge, huge.size());
    Assertions.assertEquals(8000000001L, huge.size());
  }

  /**
   * How to test numbers against a list of ranges.
   *
   * <p>Problem: The first lines list the ranges of ticket numbers that are valid. The lines after the blank line
   * list the numbers of the tickets that were handed in. How many of the tickets are valid?</p>
   */
  @Test
  void countNumbersInAnyRange() {
    List<String> input = List.of(
        "100-199",
        "250-260",
        "400-999",
        "",
        "150",
        "200",
        "255",
        "399",
        "400",
        "1000"
    );

    // The blank line splits the input in two blocks: the ranges and the tickets
    List<List<String>> blocks = Helper.blocks(input);
    List<Range> validRanges = new ArrayList<>();
    for (String line : blocks.get(0)) {
      validRanges.add(new Range(line));
    }

    int validTickets = 0;
    for (String line : blocks.get(1)) {
      long ticket = Long.parseLong(line);
      Range matchingRange = null;
      for (Range range : validRanges) {
        if (range.contains(ticket)) {
          matchingRange = range;
        }
      }
      if (matchingRange != null) {
        validTickets++;
        log.info("Ticket {} is valid, it is in range {}", ticket, matchingRange);
      }
      else {
        log.info("Ticket {} is not valid", ticket);
      }
    }
    log.info("Valid tickets: {}", validTickets);
    Assertions.assertEquals(3, validTickets);
  }

  /**
   * How to compare two ranges with each other.
   *
   * <p>Problem: Each line holds the ranges of sections that two workers have been told to clean. In how many pairs
   * do the two workers share at least one section? In how many pairs does one worker have all the sections of the
   * other worker? How many sections are cleaned twice in total?</p>
   */
  @Test
  void overlapAndIntersection() {
    List<String> input = List.of(
        "2-4,6-8",
        "2-6,4-8",
        "1-9,3-5",
        "5-7,7-9",
        "10-12,13-20"
    );

    int overlappingPairs = 0;
    int fullyContainedPairs = 0;
    long sectionsCleanedTwice = 0;

    for (String line : input) {
      String[] parts = line.split(",");
      Range first = new Range(parts[0]);
      Range second = new Range(parts[1]);

      // overlaps answers yes or no. Ranges that only share an end, such as 5-7 and 7-9, do overlap.
      if (!first.overlaps(second)) {
        log.info("{} and {} do not overlap", first, second);
        // The intersection of ranges that do not overlap is null
        Assertions.assertNull(first.intersection(second));
        continue;
      }
      overlappingPairs++;

      // intersection gives the part that the two ranges have in common, as a new range
      Range common = first.intersection(second);
      sectionsCleanedTwice += common.size();

      // One range holds all of the other if the common part is as big as the smallest of the two
      boolean fullyContained = common.size() == Math.min(first.size(), second.size());
      if (fullyContained) {
        fullyContainedPairs++;
      }
      log.info("{} and {} have {} in common, which is {} sections. One has all of the other: {}", first, second,
          common, common.size(), fullyContained);
    }

    log.info("Overlapping pairs: {}. Pairs where one has all of the other: {}. Sections cleaned twice: {}",
        overlappingPairs, fullyContainedPairs, sectionsCleanedTwice);
    Assertions.assertEquals(3, overlappingPairs);
    Assertions.assertEquals(1, fullyContainedPairs);
    Assertions.assertEquals(7, sectionsCleanedTwice);
  }

  /**
   * How to merge ranges that overlap, so that every number is covered by one range only.
   *
   * <p>Problem: Each range lists the numbers of the seats that a group has booked. Some seats have been booked by
   * more than one group. How many different seats are booked?</p>
   */
  @Test
  void mergeOverlappingRanges() {
    List<Range> bookings = new ArrayList<>();
    for (String text : List.of("1-4", "10-15", "3-6", "14-20", "30-30", "6-8")) {
      bookings.add(new Range(text));
    }

    // Adding the sizes of the ranges as they are counts the seats booked twice two times
    long sumOfSizes = 0;
    for (Range range : bookings) {
      sumOfSizes += range.size();
    }
    log.info("Bookings: {}. Sum of sizes without merging: {}", bookings, sumOfSizes);
    Assertions.assertEquals(25, sumOfSizes);

    // Each call merges one pair of overlapping ranges. Continue with the ranges of the previous result
    // until the result says that nothing was reduced.
    Range.OverlapResult result = Range.reduceOverlaps(bookings);
    while (result.reduced()) {
      log.info("Merged two ranges, giving: {}", result.ranges());
      result = Range.reduceOverlaps(result.ranges());
    }

    // The merged ranges come in no particular order, so sort them by their lowest number for reading
    List<Range> merged = new ArrayList<>(result.ranges());
    merged.sort(Comparator.comparingLong(Range::getMin));

    long bookedSeats = 0;
    for (Range range : merged) {
      bookedSeats += range.size();
    }
    log.info("Merged ranges: {}. Different seats booked: {}", merged, bookedSeats);

    Assertions.assertEquals("[1-8, 10-20, 30-30]", merged.toString());
    Assertions.assertEquals(20, bookedSeats);

    // The list passed to the function is not changed
    Assertions.assertEquals(6, bookings.size());
  }

}
