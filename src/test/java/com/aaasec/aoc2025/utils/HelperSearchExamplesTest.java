package com.aaasec.aoc2025.utils;

import com.aaasec.aoc2025.utils.Matrix.Location;
import com.aaasec.aoc2025.utils.Matrix.Move;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Examples of how to use the search functions of {@link Helper} on a map: bfs, distances and dijkstra.
 *
 * <p>All three functions work in the same way. You describe the problem by stating where to start and, with a
 * function of your own, which places can be reached in one step from any place. The search function then does the
 * searching. In these examples the places are locations in a {@link Matrix}. See {@link HelperBfsTest} for
 * examples where the search is not about a map.</p>
 *
 * <p>Which function to use:</p>
 * <ul>
 *   <li>bfs: the shortest way to a goal, when every step costs the same</li>
 *   <li>distances: the number of steps to every place that can be reached, when there is no single goal</li>
 *   <li>dijkstra: the cheapest way to a goal, when different steps have different costs</li>
 * </ul>
 */
@Slf4j
class HelperSearchExamplesTest {

  /** A small maze where # is a wall, S is the start and E is the end */
  public static final List<String> MAZE = List.of(
      "#########",
      "#S..#...#",
      "#.#.#.#.#",
      "#.#...#E#",
      "#########"
  );

  /**
   * Provides the locations that can be stepped to from a location in the maze. This is the function that
   * describes the maze to the search functions.
   *
   * @param maze the maze
   * @param from the location to step from
   * @return the neighbors to the north, east, south and west that are inside the maze and are not walls
   */
  private List<Location> openNeighbors(Matrix maze, Location from) {
    List<Location> neighbors = new ArrayList<>();
    // The straight directions are the even numbers: north 0, east 2, south 4 and west 6
    for (int direction = 0; direction < 8; direction += 2) {
      Move move = maze.move(from, direction);
      if (!move.outside() && !maze.getValue(move.location()).equals("#")) {
        neighbors.add(move.location());
      }
    }
    return neighbors;
  }

  /**
   * How to find the shortest way through a maze.
   *
   * <p>Problem: What is the fewest number of steps from S to E, when you can step up, down, left and right but not
   * through walls?</p>
   */
  @Test
  void shortestWayThroughMaze() {
    Matrix maze = new Matrix(MAZE);
    Location start = maze.find("S");
    Location end = maze.find("E");

    // bfs is given three things:
    //   1. the location to start from
    //   2. a function that for any location gives the locations one step away
    //   3. a test that tells if a location is the goal
    // "location -> ..." means: this is what to do when the search hands over a location.
    List<Location> path = Helper.bfs(
        start,
        location -> openNeighbors(maze, location),
        location -> location.equals(end));

    // The path holds every location from start to end, so the number of steps is one less than its size
    int steps = path.size() - 1;
    log.info("The shortest way from {} to {} is {} steps", start, end, steps);
    Assertions.assertEquals(12, steps);
    Assertions.assertEquals(start, path.get(0));
    Assertions.assertEquals(end, path.get(path.size() - 1));

    // Show the way by marking it on a copy of the maze
    Matrix picture = new Matrix(maze.getValues());
    for (Location location : path) {
      if (!location.equals(start) && !location.equals(end)) {
        picture.setValue(location, "o");
      }
    }
    log.info("The shortest way:\n{}", picture);

    // If the goal can not be reached, the path is empty. Here the goal is a location inside a wall.
    Location insideWall = new Location(0, 0);
    List<Location> noPath = Helper.bfs(
        start,
        location -> openNeighbors(maze, location),
        location -> location.equals(insideWall));
    Assertions.assertTrue(noPath.isEmpty());
  }

  /**
   * How to get the number of steps to every place that can be reached.
   *
   * <p>Problem: How many locations of the maze can be reached from S in at most 4 steps? Which location is the
   * furthest away from S, and how many steps away is it?</p>
   */
  @Test
  void stepsToEveryLocation() {
    Matrix maze = new Matrix(MAZE);
    Location start = maze.find("S");

    // distances is given the start and the same kind of function as bfs, but no goal.
    // The result holds every location that can be reached and its number of steps from the start.
    Map<Location, Integer> distances = Helper.distances(start, location -> openNeighbors(maze, location));
    log.info("Locations that can be reached, the start included: {}", distances.size());
    Assertions.assertEquals(15, distances.size());

    int withinFourSteps = 0;
    Location furthest = start;
    for (Map.Entry<Location, Integer> entry : distances.entrySet()) {
      if (entry.getValue() <= 4) {
        withinFourSteps++;
      }
      if (entry.getValue() > distances.get(furthest)) {
        furthest = entry.getKey();
      }
    }
    int stepsToFurthest = distances.get(furthest);
    log.info("Locations within 4 steps: {}. The furthest location is {} at {} steps", withinFourSteps, furthest,
        stepsToFurthest);
    Assertions.assertEquals(7, withinFourSteps);
    Assertions.assertEquals(maze.find("E"), furthest);
    Assertions.assertEquals(12, stepsToFurthest);

    // Show the distances by writing the last digit of each distance on a copy of the maze
    Matrix picture = new Matrix(maze.getValues());
    for (Map.Entry<Location, Integer> entry : distances.entrySet()) {
      picture.setValue(entry.getKey(), String.valueOf(entry.getValue() % 10));
    }
    log.info("The last digit of the number of steps to each location:\n{}", picture);
  }

  /**
   * How to find the cheapest way when steps have different costs.
   *
   * <p>Problem: Each cell of the map holds the cost of stepping into that cell. What is the lowest total cost of
   * going from the top left corner to the bottom right corner, when you can step up, down, left and right? The
   * cost of the cell you start in is not counted.</p>
   */
  @Test
  void cheapestWayOverTerrain() {
    Matrix terrain = new Matrix(List.of(
        "111",
        "991",
        "111",
        "199",
        "111"
    ));
    Location start = new Location(0, 0);
    Location end = new Location(terrain.getRows() - 1, terrain.getCols() - 1);

    // dijkstra is given the same three things as bfs. The difference is that the function gives a map,
    // where each location one step away comes with the cost of taking that step.
    Helper.Route<Location> route = Helper.dijkstra(
        start,
        location -> stepsWithCost(terrain, location),
        location -> location.equals(end));

    log.info("The cheapest way costs {} and takes {} steps", route.cost(), route.path().size() - 1);
    Assertions.assertEquals(10, route.cost());
    Assertions.assertEquals(10, route.path().size() - 1);

    Matrix picture = new Matrix(terrain.getValues());
    for (Location location : route.path()) {
      picture.setValue(location, "o");
    }
    log.info("The cheapest way goes around the expensive cells:\n{}", picture);

    // The way with the fewest steps is another way. bfs does not look at costs and goes straight through
    // the expensive cells, in 6 steps.
    List<Location> fewestSteps = Helper.bfs(
        start,
        location -> stepsWithCost(terrain, location).keySet(),
        location -> location.equals(end));
    long costOfFewestSteps = 0;
    for (Location location : fewestSteps) {
      if (!location.equals(start)) {
        costOfFewestSteps += Long.parseLong(terrain.getValue(location));
      }
    }
    log.info("The way with the fewest steps takes {} steps but costs {}", fewestSteps.size() - 1,
        costOfFewestSteps);
    Assertions.assertEquals(6, fewestSteps.size() - 1);
    Assertions.assertTrue(costOfFewestSteps > route.cost());
  }

  /**
   * Provides the locations that can be stepped to on the terrain, each with the cost of stepping there.
   *
   * @param terrain the map where each cell holds the cost of stepping into it
   * @param from the location to step from
   * @return the neighbors to the north, east, south and west that are inside the map, with the cost of each
   */
  private Map<Location, Long> stepsWithCost(Matrix terrain, Location from) {
    Map<Location, Long> steps = new LinkedHashMap<>();
    for (int direction = 0; direction < 8; direction += 2) {
      Move move = terrain.move(from, direction);
      if (!move.outside()) {
        steps.put(move.location(), Long.parseLong(terrain.getValue(move.location())));
      }
    }
    return steps;
  }

}
