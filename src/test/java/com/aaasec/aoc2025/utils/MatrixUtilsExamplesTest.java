package com.aaasec.aoc2025.utils;

import com.aaasec.aoc2025.utils.Matrix.Location;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

/**
 * Examples of how to use the functions of {@link MatrixUtils}.
 */
@Slf4j
class MatrixUtilsExamplesTest {

  /**
   * How to remove cells that are not surrounded by enough cells of their own kind, round after round.
   *
   * <p>Problem: The map shows crates (@) on a floor. A crate can be lifted away if it has at most 3 other crates
   * among its 8 neighbors. Lifting crates away makes more crates possible to lift. How many crates can be lifted
   * away in the first round, and how many in total when the lifting continues until no more crates can be
   * lifted?</p>
   */
  @Test
  void removeExposedCellsUntilNothingChanges() {
    Matrix floor = new Matrix(List.of(
        "..@@.",
        "@@@@.",
        "@@@@@",
        ".@@@.",
        "..@.."
    ));
    log.info("The floor at start:\n{}", floor);

    // One call is one round. All crates are judged from the floor as it was before the round.
    // The result holds a new matrix and the number of crates that were replaced with "."
    MatrixUtils.RR result = MatrixUtils.removeFromMatrix(floor, "@", ".");
    log.info("Round 1 lifted {} crates:\n{}", result.removed(), result.matrix());
    Assertions.assertEquals(4, result.removed());

    // The floor passed to the function is not changed
    Assertions.assertEquals("@", floor.getValue(new Location(0, 3)));
    Assertions.assertEquals(".", result.matrix().getValue(new Location(0, 3)));

    // Continue with the matrix of the previous result until a round lifts nothing
    int total = result.removed();
    int round = 1;
    while (result.removed() > 0) {
      result = MatrixUtils.removeFromMatrix(result.matrix(), "@", ".");
      round++;
      total += result.removed();
      log.info("Round {} lifted {} crates:\n{}", round, result.removed(), result.matrix());
    }
    log.info("Crates lifted in total: {}. Crates left: {}", total, result.matrix().findAll("@").size());

    // Every crate was either lifted or is left
    Assertions.assertEquals(floor.findAll("@").size(), total + result.matrix().findAll("@").size());
    Assertions.assertEquals(15, total);
    Assertions.assertEquals(0, result.matrix().findAll("@").size());
  }

  /**
   * How to replace cells by a rule of your own, by stating which value to count around each cell, how far away to
   * count, and the highest count at which the cell is replaced.
   *
   * <p>Problem: The map shows trees (T). A tree is lonely if there is at most 1 other tree within 2 cells of it.
   * Mark the lonely trees with L. How many trees are lonely?</p>
   */
  @Test
  void replaceCellsByOwnRule() {
    Matrix forest = new Matrix(List.of(
        "T....T",
        "......",
        "..TT..",
        "......",
        "T....."
    ));

    // Replace "T" with "L" where the number of "T" within radius 2 is 1 or lower
    MatrixUtils.RR result = MatrixUtils.removeFromMatrix(forest, "T", "L", 2, "T", 1);
    log.info("Lonely trees: {}\n{}", result.removed(), result.matrix());

    Assertions.assertEquals(3, result.removed());
    Assertions.assertEquals("L....L\n......\n..TT..\n......\nL.....\n", result.matrix().toString());
  }



}
