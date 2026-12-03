package com.aaasec.aoc2025.utils;

import com.aaasec.aoc2025.utils.Matrix.Edge;
import com.aaasec.aoc2025.utils.Matrix.Location;
import com.aaasec.aoc2025.utils.Matrix.Move;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Examples of how to use {@link Matrix} for puzzle input that is drawn as a map.
 *
 * <p>Each test is a small problem of a kind that is common in puzzles. Run a test and read the log output together
 * with the code to see what each function gives.</p>
 */
@Slf4j
class MatrixExamplesTest {

  /** A small maze where # is a wall, S is the start and E is the end */
  public static final List<String> MAZE = List.of(
      "#########",
      "#S..#...#",
      "#.#.#.#.#",
      "#.#...#E#",
      "#########"
  );

  /**
   * How to create a matrix from input lines, read cells and change cells.
   */
  @Test
  void createReadAndChange() {

    // The input lines can be passed as they are. Each character becomes one cell.
    Matrix matrix = new Matrix(MAZE);
    log.info("The matrix has {} rows and {} columns and looks like this:\n{}", matrix.getRows(), matrix.getCols(),
        matrix);
    Assertions.assertEquals(5, matrix.getRows());
    Assertions.assertEquals(9, matrix.getCols());

    // A cell is identified by row first and column second, both counted from 0 at the top left corner.
    // Row 1, column 1 is the second character of the second line.
    Location location = new Location(1, 1);
    String value = matrix.getValue(location);
    log.info("The value at row {} column {} is {}", location.row(), location.col(), value);
    Assertions.assertEquals("S", value);

    // To change cells without changing the original, make a copy first
    Matrix copy = new Matrix(matrix.getValues());
    copy.setValue(new Location(1, 2), "o");
    copy.setValue(new Location(1, 3), "o");
    log.info("A copy with two cells changed:\n{}", copy);
    Assertions.assertEquals("o", copy.getValue(new Location(1, 2)));
    Assertions.assertEquals(".", matrix.getValue(new Location(1, 2)));

    // Going through every cell is two loops, rows on the outside and columns on the inside
    int openCells = 0;
    for (int row = 0; row < matrix.getRows(); row++) {
      for (int col = 0; col < matrix.getCols(); col++) {
        if (!matrix.getValue(new Location(row, col)).equals("#")) {
          openCells++;
        }
      }
    }
    log.info("Number of cells that are not a wall: {}", openCells);
    Assertions.assertEquals(15, openCells);
  }

  /**
   * How to find where values are in the matrix.
   */
  @Test
  void findValues() {
    Matrix matrix = new Matrix(MAZE);

    // find gives the first location of a value, which is what you need for a value that appears once
    Location start = matrix.find("S");
    Location end = matrix.find("E");
    log.info("S is at {} and E is at {}", start, end);
    Assertions.assertEquals(new Location(1, 1), start);
    Assertions.assertEquals(new Location(3, 7), end);

    // find gives null if the value is not in the matrix
    Assertions.assertNull(matrix.find("X"));

    // findAll gives every location of a value
    List<Location> walls = matrix.findAll("#");
    log.info("There are {} walls. The first three are at {}, {} and {}", walls.size(), walls.get(0), walls.get(1),
        walls.get(2));
    Assertions.assertEquals(30, walls.size());
  }

  /**
   * How to move in the matrix one step at a time and find out what the move leads to.
   *
   * <p>Problem: Start at S and walk east. How many steps can you take before the next step would hit a wall?</p>
   */
  @Test
  void moveStepByStep() {
    Matrix matrix = new Matrix(MAZE);
    Location current = matrix.find("S");

    int steps = 0;
    while (true) {
      // A move does not change anything. It tells where one step in the direction leads.
      Move move = matrix.move(current, Matrix.EAST);
      String valueAhead = matrix.getValue(move.location());
      log.info("From {} a step east leads to {} which holds {}", current, move.location(), valueAhead);
      if (valueAhead.equals("#")) {
        break;
      }
      // Take the step by making the location of the move the current location
      current = move.location();
      steps++;
    }
    log.info("Took {} steps and stopped at {}", steps, current);
    Assertions.assertEquals(2, steps);
    Assertions.assertEquals(new Location(1, 3), current);

    // A move can be several steps long. Two steps south of S:
    Move twoSouth = matrix.move(matrix.find("S"), Matrix.SOUTH, 2);
    log.info("Two steps south of S is {}", twoSouth.location());
    Assertions.assertEquals(new Location(3, 1), twoSouth.location());

    // A move that leaves the matrix is marked as outside. Always test this before reading the value of the
    // location, since getValue fails for a location outside the matrix.
    Move farNorth = matrix.move(matrix.find("S"), Matrix.NORTH, 5);
    log.info("Five steps north of S is {} and outside is {}", farNorth.location(), farNorth.outside());
    Assertions.assertTrue(farNorth.outside());
    Assertions.assertEquals(new Location(-4, 1), farNorth.location());
  }

  /**
   * How to walk in a direction and turn, using the numbers of the directions.
   *
   * <p>Problem: A guard starts at ^ facing north and walks straight ahead. When the next cell holds an obstacle (#),
   * the guard turns 90 degrees to the right instead of stepping. How many different cells has the guard been on
   * when it walks out of the map?</p>
   */
  @Test
  void walkAndTurn() {
    Matrix matrix = new Matrix(List.of(
        ".#.....",
        "......#",
        ".......",
        ".^.....",
        "....#.."
    ));

    Location current = matrix.find("^");
    int direction = Matrix.NORTH;
    Set<Location> visited = new HashSet<>();
    visited.add(current);

    while (true) {
      Move move = matrix.move(current, direction);
      if (move.outside()) {
        log.info("At {} the next step in direction {} leaves the map", current, direction);
        break;
      }
      if (matrix.getValue(move.location()).equals("#")) {
        // The directions are numbered clockwise in steps of 45 degrees, so adding 2 is a turn to the right.
        // The number can grow beyond 7 without problems, since the move functions wrap it around.
        direction = direction + 2;
        log.info("Obstacle ahead at {}. Turning right to direction {}", move.location(), direction);
        continue;
      }
      current = move.location();
      visited.add(current);
    }

    // Show where the guard has been by marking the cells on a copy of the map
    Matrix picture = new Matrix(matrix.getValues());
    for (Location location : visited) {
      picture.setValue(location, "X");
    }
    log.info("The guard visited {} cells:\n{}", visited.size(), picture);
    Assertions.assertEquals(10, visited.size());
  }

  /**
   * How to move without a matrix, using only a location. This is for when there is no map with a fixed size, for
   * example when following instructions on an endless plane.
   */
  @Test
  void moveLocationWithoutMatrix() {
    Location start = new Location(5, 5);

    // North is up, which is towards row 0, so the row gets lower
    Assertions.assertEquals(new Location(4, 5), start.move(Matrix.NORTH));
    // Diagonal directions change both row and column
    Assertions.assertEquals(new Location(2, 8), start.move(Matrix.NORTH_EAST, 3));
    // There is nothing to be outside of, so negative rows and columns are fine
    Assertions.assertEquals(new Location(5, -5), start.move(Matrix.WEST, 10));

    // All 8 neighbors of a location are the moves in directions 0 to 7
    List<Location> neighbors = new ArrayList<>();
    for (int direction = 0; direction < 8; direction++) {
      neighbors.add(start.move(direction));
    }
    log.info("The 8 neighbors of {} clockwise from north: {}", start, neighbors);
    Assertions.assertEquals(8, neighbors.size());

    // The 4 straight neighbors are the even directions: north 0, east 2, south 4 and west 6
    List<Location> straightNeighbors = new ArrayList<>();
    for (int direction = 0; direction < 8; direction += 2) {
      straightNeighbors.add(start.move(direction));
    }
    log.info("The 4 straight neighbors of {}: {}", start, straightNeighbors);
    Assertions.assertEquals(
        List.of(new Location(4, 5), new Location(5, 6), new Location(6, 5), new Location(5, 4)),
        straightNeighbors);

    // Directions wrap around: 8 is north again, 10 is east and -2 is west
    Assertions.assertEquals(start.move(Matrix.NORTH), start.move(8));
    Assertions.assertEquals(start.move(Matrix.EAST), start.move(10));
    Assertions.assertEquals(start.move(Matrix.WEST), start.move(-2));
  }

  /**
   * How to find out if a location is on the edge of the matrix.
   */
  @Test
  void edgesAndCorners() {
    Matrix matrix = new Matrix(MAZE);

    // The top left corner is on the top edge and on the left edge, which makes it a corner
    Edge topLeft = matrix.isOnEdge(new Location(0, 0));
    log.info("Top left corner: {}", topLeft);
    Assertions.assertTrue(topLeft.top());
    Assertions.assertTrue(topLeft.left());
    Assertions.assertTrue(topLeft.corner());
    Assertions.assertFalse(topLeft.none());

    // A location in the middle of the top row is on the top edge only
    Edge topMiddle = matrix.isOnEdge(new Location(0, 4));
    Assertions.assertTrue(topMiddle.top());
    Assertions.assertFalse(topMiddle.corner());

    // A location inside the matrix is on no edge
    Edge inside = matrix.isOnEdge(new Location(2, 4));
    log.info("Inside the matrix: {}", inside);
    Assertions.assertTrue(inside.none());

    // A move also tells which edge it landed on. From row 1 column 6, two steps east lands in the last column.
    Move move = matrix.move(new Location(1, 6), Matrix.EAST, 2);
    log.info("Moving two steps east from row 1 column 6 lands on {} with edge {}", move.location(), move.edge());
    Assertions.assertFalse(move.outside());
    Assertions.assertTrue(move.edge().right());
  }

  /**
   * How to count the cells around a location that hold a value.
   */
  @Test
  void countCellsAround() {
    Matrix matrix = new Matrix(List.of(
        "@@.",
        "@..",
        "..@"
    ));

    // Radius 1 counts among the 8 cells next to the location, diagonal cells included.
    // The location itself is never counted, and cells outside the matrix are ignored.
    int aroundCorner = matrix.countAdjecent(new Location(0, 0), 1, "@");
    int aroundCenter = matrix.countAdjecent(new Location(1, 1), 1, "@");
    log.info("@ next to the top left corner: {}. @ next to the center: {}", aroundCorner, aroundCenter);
    Assertions.assertEquals(2, aroundCorner);
    Assertions.assertEquals(4, aroundCenter);

    // Radius 2 counts in the 5 x 5 square around the location, which here reaches the whole matrix
    int withinTwo = matrix.countAdjecent(new Location(0, 0), 2, "@");
    log.info("@ within 2 cells of the top left corner: {}", withinTwo);
    Assertions.assertEquals(3, withinTwo);
  }

  /**
   * How to turn and flip a matrix.
   *
   * <p>Problem: A shape may be turned and flipped in any way before it is placed. In how many different ways can the
   * shape be oriented?</p>
   */
  @Test
  void rotateMirrorAndTranspose() {
    Matrix shape = new Matrix(List.of(
        "###",
        "#.."
    ));
    log.info("The shape:\n{}", shape);

    // Every function gives a new matrix and leaves the original as it is
    log.info("rotateRight (the top row becomes the right column):\n{}", shape.rotateRight());
    log.info("rotateLeft (the top row becomes the left column):\n{}", shape.rotateLeft());
    log.info("mirrorLeftRight:\n{}", shape.mirrorLeftRight());
    log.info("mirrorTopBottom:\n{}", shape.mirrorTopBottom());
    log.info("transpose (rows become columns):\n{}", shape.transpose());

    Assertions.assertEquals("##\n.#\n.#\n", shape.rotateRight().toString());
    Assertions.assertEquals("#.\n#.\n##\n", shape.rotateLeft().toString());
    Assertions.assertEquals("###\n..#\n", shape.mirrorLeftRight().toString());
    Assertions.assertEquals("#..\n###\n", shape.mirrorTopBottom().toString());
    Assertions.assertEquals("##\n#.\n#.\n", shape.transpose().toString());

    // A rotated matrix has the number of rows and columns swapped
    Assertions.assertEquals(3, shape.rotateRight().getRows());
    Assertions.assertEquals(2, shape.rotateRight().getCols());

    // Solving the problem: turn the shape four times, and do the same with the flipped shape.
    // Storing the text of each orientation in a set removes the orientations that look the same.
    int orientations = countOrientations(shape);
    log.info("The shape can be oriented in {} different ways", orientations);
    Assertions.assertEquals(8, orientations);

    // A square looks the same however it is turned and flipped
    Matrix square = new Matrix(List.of(
        "##",
        "##"
    ));
    Assertions.assertEquals(1, countOrientations(square));
  }

  private int countOrientations(Matrix shape) {
    Set<String> orientations = new HashSet<>();
    Matrix turned = shape;
    Matrix turnedAndFlipped = shape.mirrorLeftRight();
    for (int turn = 0; turn < 4; turn++) {
      orientations.add(turned.toString());
      orientations.add(turnedAndFlipped.toString());
      turned = turned.rotateRight();
      turnedAndFlipped = turnedAndFlipped.rotateRight();
    }
    return orientations.size();
  }

  /**
   * How to see a collection of locations as a picture.
   *
   * <p>Problem: The answer is a letter drawn by a set of points, and the points can be anywhere on an endless
   * plane. What is the letter?</p>
   */
  @Test
  void drawLocations() {
    List<Location> points = List.of(
        new Location(10, 20),
        new Location(11, 20),
        new Location(12, 20),
        new Location(12, 21),
        new Location(12, 22)
    );

    // The matrix is cropped to the points, so it does not matter where on the plane the points are
    Matrix picture = Matrix.of(points, "#", ".");
    log.info("The points drawn as a picture:\n{}", picture);
    Assertions.assertEquals("#..\n#..\n###\n", picture.toString());
    Assertions.assertEquals(3, picture.getRows());
    Assertions.assertEquals(3, picture.getCols());
  }

}
