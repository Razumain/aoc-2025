package com.aaasec.aoc2025.utils;

import com.aaasec.aoc2025.utils.Matrix.Location;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Examples of how to use the math functions of {@link Helper}: polygonCells, polygonBorderCells, polygonDoubleArea
 * and chineseRemainder.
 */
@Slf4j
class HelperMathExamplesTest {

  /**
   * How to count the cells covered by a shape that is described by its outline.
   *
   * <p>Problem: A digger follows instructions, each with a direction (R, D, L, U) and a number of cells, and digs a
   * trench that ends where it started. Then everything inside the trench is dug out as well. How many cells are dug
   * out in total?</p>
   *
   * <p>The polygon functions only need the corners of the outline. This makes them work just as well when the
   * instructions say millions of cells, where it is not possible to draw the outline in a matrix and count.</p>
   */
  @Test
  void cellsInsideOutline() {
    List<String> instructions = List.of("R 4", "D 2", "R 3", "D 3", "L 7", "U 5");

    // Follow the instructions from any start location and remember the corner where each instruction ends.
    // A location can be moved several steps at once, in a direction given by the constants of Matrix.
    List<Location> corners = new ArrayList<>();
    Location current = new Location(0, 0);
    for (String instruction : instructions) {
      int direction = switch (instruction.charAt(0)) {
        case 'R' -> Matrix.EAST;
        case 'D' -> Matrix.SOUTH;
        case 'L' -> Matrix.WEST;
        default -> Matrix.NORTH;
      };
      long cells = Helper.numbers(instruction).get(0);
      current = current.move(direction, (int) cells);
      corners.add(current);
    }
    log.info("The corners of the trench: {}", corners);

    // The last instruction must lead back to the start for the outline to be closed
    Assertions.assertEquals(new Location(0, 0), current);

    // polygonBorderCells is the trench itself and polygonCells is the trench with everything inside it
    long trench = Helper.polygonBorderCells(corners);
    long total = Helper.polygonCells(corners);
    log.info("The trench is {} cells. With the inside dug out it is {} cells, so the inside is {} cells", trench,
        total, total - trench);
    Assertions.assertEquals(24, trench);
    Assertions.assertEquals(42, total);

    // For a shape this small the result can be checked by drawing it and counting.
    // The shape is rows 0 to 1 with columns 0 to 4, and rows 2 to 5 with columns 0 to 7.
    Set<Location> cells = new HashSet<>();
    for (int row = 0; row <= 5; row++) {
      int lastCol = row < 2 ? 4 : 7;
      for (int col = 0; col <= lastCol; col++) {
        cells.add(new Location(row, col));
      }
    }
    log.info("The dug out cells:\n{}", Matrix.of(cells, "#", "."));
    Assertions.assertEquals(cells.size(), total);
  }

  /**
   * The difference between counting cells and measuring area.
   *
   * <p>polygonCells counts cells, where a corner is a whole cell. polygonDoubleArea measures the area between
   * corners that are points without size, as in geometry. The area is given multiplied by 2, since the area of a
   * shape with corners at whole numbers can end in .5 and the result is a whole number.</p>
   */
  @Test
  void cellsComparedWithArea() {

    // A rectangle with corners 3 columns and 2 rows apart
    List<Location> rectangle = List.of(
        new Location(0, 0), new Location(0, 3), new Location(2, 3), new Location(2, 0));

    // As geometry it is 3 wide and 2 high, with the area 6
    long doubleArea = Helper.polygonDoubleArea(rectangle);
    // As cells it covers columns 0 to 3 and rows 0 to 2, which is 4 x 3 = 12 cells
    long cells = Helper.polygonCells(rectangle);
    log.info("Rectangle: the area is {} and the number of cells is {}", doubleArea / 2.0, cells);
    Assertions.assertEquals(12, doubleArea);
    Assertions.assertEquals(12, cells);

    // The corners can be listed clockwise or counterclockwise with the same result
    List<Location> otherWay = List.of(
        new Location(2, 0), new Location(2, 3), new Location(0, 3), new Location(0, 0));
    Assertions.assertEquals(12, Helper.polygonCells(otherWay));

    // A triangle with an area that is not a whole number: half of 3 x 1 is 1.5
    List<Location> triangle = List.of(new Location(0, 0), new Location(0, 3), new Location(1, 0));
    long triangleDoubleArea = Helper.polygonDoubleArea(triangle);
    log.info("Triangle: the area is {}", triangleDoubleArea / 2.0);
    Assertions.assertEquals(3, triangleDoubleArea);
  }

  /**
   * How to find a number from the remainders it gives.
   *
   * <p>Problem: Three wheels turn one tooth every second. The wheels have 5, 7 and 9 teeth, and each wheel has a
   * mark on one tooth. A wheel shows its mark every time the number of seconds divided by its number of teeth
   * gives a certain remainder: remainder 3 for the wheel with 5 teeth, 1 for the wheel with 7 teeth and 4 for the
   * wheel with 9 teeth. After how many seconds do all three wheels show their marks at the same time for the
   * first time?</p>
   */
  @Test
  void numberFromRemainders() {
    List<Long> teeth = List.of(5L, 7L, 9L);
    List<Long> remainders = List.of(3L, 1L, 4L);

    // The result is the smallest number that gives remainder 3 when divided by 5, remainder 1 when divided
    // by 7 and remainder 4 when divided by 9
    BigInteger seconds = Helper.chineseRemainder(remainders, teeth);
    log.info("All wheels show their marks after {} seconds", seconds);
    Assertions.assertEquals(BigInteger.valueOf(148), seconds);

    // Check the result against each wheel
    for (int wheel = 0; wheel < teeth.size(); wheel++) {
      long remainder = seconds.longValue() % teeth.get(wheel);
      log.info("{} divided by {} gives the remainder {}", seconds, teeth.get(wheel), remainder);
      Assertions.assertEquals(remainders.get(wheel).longValue(), remainder);
    }

    // For numbers this small the result can also be found by trying every second from 0
    long tried = 0;
    while (tried % 5 != 3 || tried % 7 != 1 || tried % 9 != 4) {
      tried++;
    }
    Assertions.assertEquals(tried, seconds.longValue());

    // The marks then line up again every 5 x 7 x 9 = 315 seconds: at 148, 463, 778 and so on
    long nextTime = seconds.longValue() + 5 * 7 * 9;
    Assertions.assertTrue(nextTime % 5 == 3 && nextTime % 7 == 1 && nextTime % 9 == 4);
  }

  /**
   * Why the function is needed, and its limitation.
   */
  @Test
  void numberFromRemaindersWithLargeNumbers() {

    // With large divisors the result is far too big to find by trying every number from 0,
    // but the function gives it at once. The result is a BigInteger since it can be bigger than a long can hold.
    List<Long> divisors = List.of(1000003L, 1000033L, 1000037L, 1000039L);
    List<Long> remainders = List.of(17L, 4711L, 999999L, 0L);
    BigInteger result = Helper.chineseRemainder(remainders, divisors);
    log.info("The smallest number giving the remainders {} for the divisors {} is {}", remainders, divisors,
        result);
    for (int i = 0; i < divisors.size(); i++) {
      Assertions.assertEquals(BigInteger.valueOf(remainders.get(i)), result.mod(BigInteger.valueOf(divisors.get(i))));
    }

    // The function requires that no two divisors have a common factor. 4 and 6 are both divisible by 2.
    Assertions.assertThrows(ArithmeticException.class,
        () -> Helper.chineseRemainder(List.of(1L, 2L), List.of(4L, 6L)));
  }

}
