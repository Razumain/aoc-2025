package com.aaasec.aoc2025.utils;

/**
 * Helper functions for operations on a {@link Matrix}.
 */
public class MatrixUtils {

  /**
   * Replaces every cell that holds a value and has at most 3 cells with the same value among its 8 neighbors.
   * This removes the cells that are exposed, meaning cells that are not surrounded by enough cells of their own kind.
   * This is the same as calling {@link #removeFromMatrix(Matrix, String, String, int, String, int)} with radius 1,
   * the removed value as the value to count, and a maximum count of 3.
   *
   * <p>All cells are judged from the matrix as it was before the call, so the order the cells are examined in does not
   * matter. The cells exposed by this call are therefore not removed until the next call. Call the function again with
   * the returned matrix to remove them, and repeat until the count of replaced cells is 0 to remove everything that
   * can be removed.</p>
   *
   * @param matrix the matrix to examine, which is not changed
   * @param removeStr the value of the cells that can be replaced
   * @param replacementStr the value to put in the replaced cells
   * @return a new matrix with the cells replaced, and the number of cells that were replaced
   */
  public static RR removeFromMatrix(final Matrix matrix, final String removeStr, final String replacementStr) {
    return removeFromMatrix(matrix, removeStr, replacementStr, 1, removeStr, 3);
  }

  /**
   * Replaces every cell that holds a value and has few enough cells with a counted value around it.
   *
   * <p>Each cell holding removeStr is examined. The cells around it within the radius are counted if they hold
   * targetStr (see {@link Matrix#countAdjecent(Matrix.Location, int, String)}). If the count is maxCount or lower, the
   * cell is replaced with replacementStr.</p>
   *
   * <p>All cells are judged from the matrix as it was before the call, so the order the cells are examined in does not
   * matter. Call the function again with the returned matrix to continue with the cells that this call exposed.</p>
   *
   * @param matrix the matrix to examine, which is not changed
   * @param removeStr the value of the cells that can be replaced
   * @param replacementStr the value to put in the replaced cells
   * @param radius the distance from the cell within which other cells are counted, where 1 is the 8 neighbors
   * @param targetStr the value of the surrounding cells to count
   * @param maxCount the highest count of surrounding cells holding targetStr at which the cell is replaced
   * @return a new matrix with the cells replaced, and the number of cells that were replaced
   */
  public static RR removeFromMatrix(final Matrix matrix, final String removeStr, final String replacementStr,
      int radius, final String targetStr, final int maxCount) {
    Matrix newMatrix = new Matrix(matrix.getValues());
    int removed = 0;
    for (int i = 0; i < matrix.getRows(); i++) {
      for (int j = 0; j < matrix.getCols(); j++) {
        Matrix.Location loc = new Matrix.Location(i, j);
        if (matrix.getValue(loc).equals(removeStr)) {
          if (matrix.countAdjecent(loc, radius, targetStr) <= maxCount) {
            newMatrix.setValue(loc, replacementStr);
            removed++;
          }
        }
      }
    }
    return new RR(newMatrix, removed);
  }

  /**
   * The result of replacing cells in a matrix (Remove Result).
   *
   * @param matrix the new matrix with the cells replaced
   * @param removed the number of cells that were replaced, which is 0 if nothing could be replaced
   */
  public record RR(Matrix matrix, int removed) {}


}
