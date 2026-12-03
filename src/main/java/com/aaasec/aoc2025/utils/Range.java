package com.aaasec.aoc2025.utils;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

/**
 * A range of whole numbers from a lowest value to a highest value, where both the lowest and the highest value are
 * part of the range. The range 3-5 holds the numbers 3, 4 and 5.
 *
 * <p>Typical use: the input lists ranges such as "3-5", and the questions are about which numbers the ranges hold,
 * whether ranges overlap, and how many numbers they cover. A range only stores its two ends, so it works equally well
 * for ranges holding billions of numbers.</p>
 *
 * <p>Example:</p>
 * <pre>
 *   Range a = new Range("3-8");
 *   Range b = new Range(6, 12);
 *   a.size();             // 6, the numbers 3, 4, 5, 6, 7, 8
 *   a.contains(8);        // true
 *   a.overlaps(b);        // true
 *   a.intersection(b);    // 6-8
 * </pre>
 *
 * <p>See {@link #reduceOverlaps(List)} for merging a list of overlapping ranges.</p>
 */
@Getter
public class Range {

  /** The lowest number in the range */
  private long min;
  /** The highest number in the range */
  private long max;

  /**
   * Creates a range from text where the lowest and the highest number are separated by a minus sign.
   * Example: "3-5". The numbers can not be negative and the text can not hold spaces.
   *
   * @param rString the text describing the range
   */
  public Range(String rString) {
    String[] split = rString.split("-");
    this.min = Long.parseLong(split[0]);
    this.max = Long.parseLong(split[1]);
  }

  /**
   * Creates a range.
   *
   * @param min the lowest number in the range
   * @param max the highest number in the range
   */
  public Range(final long min, final long max) {
    this.min = min;
    this.max = max;
  }

  /**
   * Provides the number of numbers in the range. Example: the size of 3-5 is 3.
   *
   * @return the count of numbers in the range
   */
  public long size() {
    return max - min + 1;
  }

  /**
   * Tests if a number is in the range. The lowest and the highest number of the range are in the range.
   *
   * @param n the number to test
   * @return true if the number is in the range
   */
  public boolean contains(long n) {
    return n >= min && n <= max;
  }

  /**
   * Tests if this range and another range have at least one number in common. Example: 1-5 overlaps 5-8, since both
   * hold 5, but 1-5 does not overlap 6-8.
   *
   * @param tested the other range
   * @return true if the ranges have at least one number in common
   */
  public boolean overlaps(final Range tested) {
    /*
    Space infiltration starts when the current range is the lesser one, but infiltrates the tested range (max >= tested.min)
    Space infiltration persists until the current range is the greater one, but tested.max till infiltrates current min
     */
    return max >= tested.getMin() && tested.getMax() >= min;
  }

  /**
   * Provides the part that this range and another range have in common.
   *
   * @param other the other range
   * @return the common part of the ranges, or null if the ranges do not overlap
   */
  public Range intersection(final Range other) {
    if (!overlaps(other)) {
      return null;
    }
    return new Range(Math.max(min, other.getMin()), Math.min(max, other.getMax()));
  }

  /**
   * Provides the range as text in the same form as the input. Example: "3-5"
   *
   * @return the lowest and the highest number separated by a minus sign
   */
  @Override
  public String toString() {
    return min + "-" + max;
  }

  /**
   * Merges the first two ranges found that overlap into one range covering both. Only one pair of ranges is merged
   * in each call, so the function must be called repeatedly, with the ranges of the previous result, until the result
   * states that nothing was reduced:
   * <pre>
   *   OverlapResult result = Range.reduceOverlaps(ranges);
   *   while (result.reduced()) {
   *     result = Range.reduceOverlaps(result.ranges());
   *   }
   *   List&lt;Range&gt; merged = result.ranges();   // no range overlaps another range
   * </pre>
   *
   * <p>Typical use: the input is a list of ranges that overlap each other, and the question is how many values are
   * covered by at least one range. Counting the sizes of the original ranges counts some values several times, but
   * the sizes of the merged ranges can be added up.</p>
   *
   * <p>Ranges overlap when they share at least one value, so 1-5 and 5-8 are merged into 1-8, while 1-5 and 6-8
   * are not merged. The order of the ranges in the result is not the order of the input.</p>
   *
   * @param ranges the ranges to examine, which is not changed
   * @return the outcome, which holds a new list with one range less if two ranges were merged, or the same list if
   *         no ranges overlap
   */
  public static OverlapResult reduceOverlaps(final List<Range> ranges) {
    List<Range> reducedRanges = new ArrayList<>();
    for (int i = 0; i < ranges.size(); i++) {
      Range r1 = ranges.get(i);
      for (int j = i + 1; j < ranges.size(); j++) {
        if (i == j) continue;
        Range r2 = ranges.get(j);
        if (r1.overlaps(r2)) {
          Range reduced = new Range(Math.min(r1.getMin(), r2.getMin()), Math.max(r1.getMax(), r2.getMax()));
          for (int k = 0; k < ranges.size(); k++) {
            if (k != i && k != j) {
              reducedRanges.add(ranges.get(k));
            }
          }
          reducedRanges.add(reduced);
          return new OverlapResult(true, reducedRanges);
        }
      }
    }
    return new OverlapResult(false, ranges);
  }

  /**
   * The result of an attempt to merge two overlapping ranges.
   *
   * @param reduced true if two ranges were merged, false if no ranges overlap
   * @param ranges the ranges after the attempt
   */
  public record OverlapResult(boolean reduced, List<Range> ranges) {
  }

}
