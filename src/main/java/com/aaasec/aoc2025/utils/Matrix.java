package com.aaasec.aoc2025.utils;

import lombok.Getter;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * A grid of cells in rows and columns, where each cell holds a text value that normally is a single character.
 * This is the class to use for puzzle input drawn as a map.
 *
 * <p>A cell is identified by a {@link Location} holding its row and its column. Row 0 is the top row and column 0 is
 * the left column, so the location (2, 5) is the cell on the third row from the top and the sixth column from the
 * left. Note that the row comes first, which is the opposite order to x and y coordinates.</p>
 *
 * <p>Example:</p>
 * <pre>
 *   Matrix matrix = new Matrix(input);                       // input lines such as "#..S"
 *   Location start = matrix.find("S");                       // where is S
 *   Move move = matrix.move(start, Matrix.SOUTH);            // one step down from S
 *   if (!move.outside() &amp;&amp; !matrix.getValue(move.location()).equals("#")) {
 *     // the step is inside the matrix and does not hit a wall
 *   }
 * </pre>
 *
 * <p>The functions are of these kinds:</p>
 * <ul>
 *   <li>Reading and changing cells: {@link #getValue(Location)}, {@link #setValue(Location, String)}</li>
 *   <li>Searching: {@link #find(String)}, {@link #findAll(String)},
 *   {@link #countAdjecent(Location, int, String)}</li>
 *   <li>Moving: {@link #move(Location, int)}, {@link Location#move(int)}, {@link #isOutOfBounds(Location)},
 *   {@link #isOnEdge(Location)}</li>
 *   <li>Making a changed copy: {@link #rotateRight()}, {@link #rotateLeft()}, {@link #mirrorLeftRight()},
 *   {@link #mirrorTopBottom()}, {@link #transpose()}</li>
 *   <li>Drawing: {@link #of(Collection, String, String)}, {@link #toString()}</li>
 * </ul>
 */
public class Matrix {

  /**
   * The directions for moving in the matrix. The directions are numbered clockwise starting with north, which is up
   * in the matrix (towards row 0). Adding 2 to a direction is a turn 90 degrees to the right and subtracting 2 is a
   * turn 90 degrees to the left. Adding 4 is a turn to the opposite direction. The functions that take a direction
   * accept any number and wrap it around, so that 8 is north again and -2 is west.
   */
  public static final int NORTH = 0;
  /** Up and to the right */
  public static final int NORTH_EAST = 1;
  /** To the right */
  public static final int EAST = 2;
  /** Down and to the right */
  public static final int SOUTH_EAST = 3;
  /** Down */
  public static final int SOUTH = 4;
  /** Down and to the left */
  public static final int SOUTH_WEST = 5;
  /** To the left */
  public static final int WEST = 6;
  /** Up and to the left */
  public static final int NORTH_WEST = 7;

  /** The values of the cells, where the first index is the row and the second index is the column */
  @Getter private final String[][] values;
  /** The number of rows */
  @Getter private final int rows;
  /** The number of columns */
  @Getter private final int cols;

  /**
   * Constructs a Matrix with the specified number of rows and columns, where no cell has a value yet. This
   * constructor is only for use inside this package, by functions that set the value of every cell themselves.
   *
   * @param rows the number of rows for the matrix
   * @param cols the number of columns for the matrix
   */
  Matrix(int rows, int cols) {
    this.values = new String[rows][cols];
    this.rows = rows;
    this.cols = cols;
  }

  /**
   * Constructs a Matrix object initialized with the provided two-dimensional array of string values.
   * The matrix dimensions (rows and columns) are determined based on the input array.
   *
   * <p>The values are copied, so this is also the way to make a copy of a matrix that can be changed without
   * changing the original: {@code Matrix copy = new Matrix(matrix.getValues());}</p>
   *
   * @param values a two-dimensional array of strings representing the initial values of the matrix,
   *               where each inner array corresponds to a row in the matrix, and all rows must have the same length
   */
  public Matrix(final String[][] values) {
    this.rows = values.length;
    this.cols = values[0].length;
    this.values = new String[rows][cols];

    for (int i = 0; i < rows; i++) {
      System.arraycopy(values[i], 0, this.values[i], 0, cols);
    }
  }

  /**
   * Constructs a Matrix object based on a list of strings, where each string represents
   * a row in the matrix. The number of rows is determined by the size of the input list,
   * and the number of columns is determined by the length of the first string in the list.
   * Each character of a string becomes the value of one cell, so that the puzzle input can be passed as it is.
   *
   * @param orgLines a list of strings, where each string corresponds to a row of the matrix
   *                 and all strings must have the same length to form a valid matrix
   */
  public Matrix(List<String> orgLines) {
    List<String> lines = new ArrayList<>(orgLines);
    this.rows = lines.size();
    this.cols = lines.get(0).length();
    values = new String[rows][cols];
    for (int i = 0; i< rows; i++) {
      for (int j = 0; j< cols; j++) {
        values[i][j] = lines.get(i).substring(j, j+1);
      }
    }
  }

  /**
   * Creates a matrix that shows a collection of locations as a picture. The matrix is just big enough to hold all
   * locations, so the location with the lowest row ends up on the first row and the location with the lowest column
   * ends up in the first column. Use toString() to print the picture.
   *
   * @param locations the locations to show, which may have negative row and column values
   * @param filled the value to put where there is a location
   * @param empty the value to put where there is no location
   * @return a matrix showing the locations
   */
  public static Matrix of(Collection<Location> locations, String filled, String empty) {
    int minRow = Integer.MAX_VALUE;
    int maxRow = Integer.MIN_VALUE;
    int minCol = Integer.MAX_VALUE;
    int maxCol = Integer.MIN_VALUE;
    for (Location loc : locations) {
      minRow = Math.min(minRow, loc.row());
      maxRow = Math.max(maxRow, loc.row());
      minCol = Math.min(minCol, loc.col());
      maxCol = Math.max(maxCol, loc.col());
    }
    Matrix matrix = new Matrix(maxRow - minRow + 1, maxCol - minCol + 1);
    for (int i = 0; i < matrix.rows; i++) {
      for (int j = 0; j < matrix.cols; j++) {
        matrix.values[i][j] = empty;
      }
    }
    for (Location loc : locations) {
      matrix.values[loc.row() - minRow][loc.col() - minCol] = filled;
    }
    return matrix;
  }

  /**
   * Finds the first location holding a value, searching row by row from the top left.
   *
   * @param value the value to find
   * @return the first location holding the value, or null if the value is not found
   */
  public Location find(String value) {
    for (int i = 0; i < rows; i++) {
      for (int j = 0; j < cols; j++) {
        if (values[i][j].equals(value)) {
          return new Location(i, j);
        }
      }
    }
    return null;
  }

  /**
   * Finds all locations holding a value, in order row by row from the top left.
   *
   * @param value the value to find
   * @return the locations holding the value, which is an empty list if the value is not found
   */
  public List<Location> findAll(String value) {
    List<Location> locations = new ArrayList<>();
    for (int i = 0; i < rows; i++) {
      for (int j = 0; j < cols; j++) {
        if (values[i][j].equals(value)) {
          locations.add(new Location(i, j));
        }
      }
    }
    return locations;
  }

  /**
   * Creates a copy of this matrix turned 90 degrees clockwise. The top row becomes the right column.
   *
   * @return the rotated matrix
   */
  public Matrix rotateRight() {
    Matrix rotated = new Matrix(cols, rows);
    for (int i = 0; i < rows; i++) {
      for (int j = 0; j < cols; j++) {
        rotated.values[j][rows - 1 - i] = values[i][j];
      }
    }
    return rotated;
  }

  /**
   * Creates a copy of this matrix turned 90 degrees counterclockwise. The top row becomes the left column.
   *
   * @return the rotated matrix
   */
  public Matrix rotateLeft() {
    Matrix rotated = new Matrix(cols, rows);
    for (int i = 0; i < rows; i++) {
      for (int j = 0; j < cols; j++) {
        rotated.values[cols - 1 - j][i] = values[i][j];
      }
    }
    return rotated;
  }

  /**
   * Creates a copy of this matrix flipped left to right. The left column becomes the right column.
   *
   * @return the mirrored matrix
   */
  public Matrix mirrorLeftRight() {
    Matrix mirrored = new Matrix(rows, cols);
    for (int i = 0; i < rows; i++) {
      for (int j = 0; j < cols; j++) {
        mirrored.values[i][cols - 1 - j] = values[i][j];
      }
    }
    return mirrored;
  }

  /**
   * Creates a copy of this matrix flipped top to bottom. The top row becomes the bottom row.
   *
   * @return the mirrored matrix
   */
  public Matrix mirrorTopBottom() {
    Matrix mirrored = new Matrix(rows, cols);
    for (int i = 0; i < rows; i++) {
      for (int j = 0; j < cols; j++) {
        mirrored.values[rows - 1 - i][j] = values[i][j];
      }
    }
    return mirrored;
  }

  /**
   * Creates a copy of this matrix where rows and columns have changed places. The top row becomes the left column.
   *
   * @return the transposed matrix
   */
  public Matrix transpose() {
    Matrix transposed = new Matrix(cols, rows);
    for (int i = 0; i < rows; i++) {
      for (int j = 0; j < cols; j++) {
        transposed.values[j][i] = values[i][j];
      }
    }
    return transposed;
  }

  /**
   * Counts the number of adjacent cells within a specified radius from a given location
   * that match the specified value in the matrix. Note that the location itself is not counted.
   *
   * <p>The cells examined form a square around the location. With radius 1 the square is 3 x 3 cells, which is the
   * 8 neighbors of the location, diagonal neighbors included. With radius 2 the square is 5 x 5 cells, which is
   * 24 cells around the location. Cells of the square that are outside the matrix are not counted.</p>
   *
   * @param loc the location in the matrix from which to search for adjacent cells
   * @param radius the radius within which to count adjacent cells
   * @param value the value to match in the adjacent cells
   * @return the count of adjacent cells within the radius that match the specified value
   */
  public int countAdjecent(Location loc, int radius, String value) {
    if (radius < 0) {
      throw new IllegalArgumentException("Radius must be non-negative");
    }
    if (radius == 0) {
      return 0;
    }
    int count = 0;
    for (int i = -radius; i <= radius; i++) {
      for (int j = -radius; j <= radius; j++) {
        if (i == 0 && j == 0) {
          continue;
        }
        Location adjLoc = new Location(loc.row + i, loc.col + j);
        if (!isOutOfBounds(adjLoc) && values[adjLoc.row][adjLoc.col].equals(value)) {
          count++;
        }
      }
    }
    return count;
  }

  /**
   * Retrieves the value at the specified location in the matrix.
   *
   * @param loc the location in the matrix specified by its row and column indices
   * @return the value stored at the specified location in the matrix
   */
  public String getValue(Location loc) {
    return values[loc.row][loc.col];
  }

  /**
   * Updates the value at the specified location in the matrix.
   *
   * @param loc the location in the matrix specified by its row and column indices
   * @param value the new value to be set at the specified location
   */
  public void setValue(Location loc, String value) {
    values[loc.row][loc.col] = value;
  }

  /**
   * Determines whether the specified location is out of the bounds of the matrix.
   *
   * @param loc the location to check, specified by its row and column indices
   * @return true if the location is outside the bounds of the matrix; false otherwise
   */
  public boolean isOutOfBounds(Location loc) {
    return loc.row < 0 || loc.row >= rows || loc.col < 0 || loc.col >= cols;
  }

  /**
   * Moves one step from a location in the given direction and reports where the move landed in this matrix.
   *
   * @param loc the location to move from
   * @param direction the direction to move, {@link #NORTH} (0) clockwise to {@link #NORTH_WEST} (7)
   * @return the result of the move
   */
  public Move move(Location loc, int direction) {
    return move(loc, direction, 1);
  }

  /**
   * Moves a number of steps from a location in the given direction and reports where the move landed in this matrix.
   *
   * @param loc the location to move from
   * @param direction the direction to move, {@link #NORTH} (0) clockwise to {@link #NORTH_WEST} (7)
   * @param steps the number of steps to move
   * @return the result of the move
   */
  public Move move(Location loc, int direction, int steps) {
    Location target = loc.move(direction, steps);
    boolean outside = isOutOfBounds(target);
    return new Move(target, outside, outside ? new Edge(false, false, false, false) : isOnEdge(target));
  }

  /**
   * Determines whether the specified location is on any edge of this matrix.
   *
   * @param loc the location to check, specified by its row and column indices
   * @return an {@code Edge} record indicating whether the location is on the
   *         left edge, right edge, top edge, bottom edge, a corner, or none.
   */
  public Edge isOnEdge(Location loc) {
    return isOnEdge(loc, rows, cols);
  }

  /**
   * Determines whether the specified location is on any edge of the matrix
   * based on the provided number of rows and columns. Use {@link #isOnEdge(Location)} to test against the size of
   * this matrix. This function is for testing against another size.
   *
   * @param loc the location to check, specified by its row and column indices
   * @param rows the total number of rows in the matrix
   * @param cols the total number of columns in the matrix
   * @return an {@code Edge} record indicating whether the location is on the
   *         left edge, right edge, top edge, bottom edge, a corner, or none.
   */
  public Edge isOnEdge(Location loc, int rows, int cols) {
    return new Edge(loc.col == 0, loc.col == cols-1, loc.row == 0, loc.row == rows-1);
  }

  /**
   * Returns a string representation of the matrix.
   * Each row of the matrix is represented as a single line in the resulting string,
   * with rows separated by newline characters.
   *
   * @return the string representation of the matrix, with rows separated by newline characters
   */
  public String toString() {
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < rows; i++) {
      for (int j = 0; j < cols; j++) {
        sb.append(values[i][j]);
      }
      sb.append("\n");
    }
    return sb.toString();
  }

  /**
   * A record representing the edges of a matrix location. It indicates whether a
   * given location lies on specific edges or corners of the matrix or none of them.
   *
   * @param left indicates if the location is on the left edge of the matrix
   * @param right indicates if the location is on the right edge of the matrix
   * @param top indicates if the location is on the top edge of the matrix
   * @param bottom indicates if the location is on the bottom edge of the matrix
   * @param corner indicates if the location is at the corner of the matrix
   * @param none indicates if the location is not on any edge or corner of the matrix
   */
  public record Edge(
      boolean left, boolean right, boolean top, boolean bottom, boolean corner, boolean none
  ) {
    public Edge(final boolean left, final boolean right, final boolean top, final boolean bottom) {
      this(left, right, top, bottom,
          (left && top) || (right && top) || (left && bottom) || (right && bottom),
          !(left || right || top || bottom));
    }
  }

  /**
   * The result of a move in a matrix.
   *
   * @param location the location where the move landed, which is outside the matrix if outside is true
   * @param outside true if the move landed outside the matrix
   * @param edge the edges of the matrix the move landed on. Reports none if the move landed outside the matrix
   */
  public record Move(
      Location location, boolean outside, Edge edge
  ) {}

  /**
   * Represents a specific row and column location in a matrix.
   *
   * This record is immutable and is used to specify a position within a matrix
   * by its row and column indices. It can be utilized for operations such as
   * retrieving, updating, or evaluating values within the matrix at a specific
   * location.
   *
   * @param row the row index of the location, starting from 0
   * @param col the column index of the location, starting from 0
   */
  public record Location(
      int row, int col
  ) {

    /** Row change per direction, where 0 is up and the directions continue clockwise to 7 for up+left */
    private static final int[] ROW_STEP = { -1, -1, 0, 1, 1, 1, 0, -1 };
    /** Column change per direction, where 0 is up and the directions continue clockwise to 7 for up+left */
    private static final int[] COL_STEP = { 0, 1, 1, 1, 0, -1, -1, -1 };

    /**
     * Returns the location one step away in the given direction.
     *
     * @param direction 0 = up, 1 = up+right, 2 = right, 3 = down+right, 4 = down, 5 = down+left, 6 = left,
     *                  7 = up+left. Values outside 0-7 wrap around, so direction + 2 is a turn 90 degrees to the right
     * @return the new location, which may be outside the matrix
     */
    public Location move(int direction) {
      return move(direction, 1);
    }

    /**
     * Returns the location a number of steps away in the given direction.
     *
     * @param direction 0 = up, continuing clockwise to 7 = up+left. Values outside 0-7 wrap around
     * @param steps the number of steps to move
     * @return the new location, which may be outside the matrix
     */
    public Location move(int direction, int steps) {
      int d = Math.floorMod(direction, 8);
      return new Location(row + ROW_STEP[d] * steps, col + COL_STEP[d] * steps);
    }
  }

}
