package com.aaasec.aoc2025.utils;

import java.math.BigInteger;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Collection of small general purpose helper functions for solving puzzles.
 *
 * <p>Reading input:</p>
 * <ul>
 *   <li>{@link #numbers(String)} and {@link #unsignedNumbers(String)} take all numbers out of a line of text</li>
 *   <li>{@link #blocks(List)} splits the input at blank lines</li>
 *   <li>{@link #getCharacterArray(String)} gives the characters of a text in a form that can be sorted</li>
 * </ul>
 *
 * <p>Working with lists:</p>
 * <ul>
 *   <li>{@link #chunk(List, int)} splits a list into groups of a fixed size</li>
 *   <li>{@link #slidingWindow(List, int)} gives every run of items that follow each other</li>
 * </ul>
 *
 * <p>Searching:</p>
 * <ul>
 *   <li>{@link #bfs(Object, Function, Predicate)} finds the shortest route when every step costs the same</li>
 *   <li>{@link #distances(Object, Function)} gives the number of steps to everything that can be reached</li>
 *   <li>{@link #dijkstra(Object, Function, Predicate)} finds the cheapest route when steps have different costs</li>
 * </ul>
 *
 * <p>Math:</p>
 * <ul>
 *   <li>{@link #polygonCells(List)}, {@link #polygonBorderCells(List)} and {@link #polygonDoubleArea(List)}
 *   measure a polygon from its corners</li>
 *   <li>{@link #chineseRemainder(List, List)} finds the number that gives a set of remainders</li>
 * </ul>
 */
public class Helper {

  /** A number with an optional minus sign directly in front of it */
  private static final Pattern SIGNED_NUMBER = Pattern.compile("-?\\d+");
  /** A number without a sign */
  private static final Pattern UNSIGNED_NUMBER = Pattern.compile("\\d+");

  private Helper() {
  }

  /**
   * Extracts all integers found in a string, ignoring all text between them. A minus sign directly in front of
   * a number makes it negative. Note that this means that "3-5" gives 3 and -5. Use {@link #unsignedNumbers(String)}
   * for input where '-' is used as a separator.
   *
   * @param text the text to extract numbers from
   * @return the numbers in the order they appear
   */
  public static List<Long> numbers(final String text) {
    return extract(SIGNED_NUMBER, text);
  }

  /**
   * Extracts all integers found in a string, treating every non digit character as a separator.
   * This means that "3-5" gives 3 and 5.
   *
   * @param text the text to extract numbers from
   * @return the numbers in the order they appear
   */
  public static List<Long> unsignedNumbers(final String text) {
    return extract(UNSIGNED_NUMBER, text);
  }

  private static List<Long> extract(final Pattern pattern, final String text) {
    List<Long> numbers = new ArrayList<>();
    Matcher matcher = pattern.matcher(text);
    while (matcher.find()) {
      numbers.add(Long.parseLong(matcher.group()));
    }
    return numbers;
  }

  /**
   * Breadth-first search. Finds a shortest route from a start state to a goal state when every step has the same cost.
   * The state class must implement equals and hashCode (use a record).
   *
   * @param start the state to start from
   * @param next function providing the states that can be reached in one step from a state
   * @param isGoal test for whether a state is a goal state
   * @param <S> the state class
   * @return the states from start to goal, both included, so the number of steps is the size - 1.
   *         An empty list if no goal state can be reached
   */
  public static <S> List<S> bfs(final S start, final Function<S, Collection<S>> next, final Predicate<S> isGoal) {
    Map<S, S> cameFrom = new HashMap<>();
    Deque<S> queue = new ArrayDeque<>();
    cameFrom.put(start, start);
    queue.add(start);
    while (!queue.isEmpty()) {
      S current = queue.poll();
      if (isGoal.test(current)) {
        return buildPath(start, current, cameFrom);
      }
      for (S n : next.apply(current)) {
        if (cameFrom.putIfAbsent(n, current) == null) {
          queue.add(n);
        }
      }
    }
    return List.of();
  }

  /**
   * Breadth-first search without a goal. Provides the number of steps from the start state to every state that
   * can be reached (flood fill). The state class must implement equals and hashCode (use a record).
   *
   * @param start the state to start from
   * @param next function providing the states that can be reached in one step from a state
   * @param <S> the state class
   * @return the number of steps to each reachable state, including the start state at 0 steps, in the order found
   */
  public static <S> Map<S, Integer> distances(final S start, final Function<S, Collection<S>> next) {
    Map<S, Integer> distances = new LinkedHashMap<>();
    Deque<S> queue = new ArrayDeque<>();
    distances.put(start, 0);
    queue.add(start);
    while (!queue.isEmpty()) {
      S current = queue.poll();
      int distance = distances.get(current) + 1;
      for (S n : next.apply(current)) {
        if (distances.putIfAbsent(n, distance) == null) {
          queue.add(n);
        }
      }
    }
    return distances;
  }

  /**
   * Dijkstra search. Finds a cheapest route from a start state to a goal state when steps have different costs.
   * Costs must not be negative. The state class must implement equals and hashCode (use a record).
   *
   * @param start the state to start from
   * @param next function providing the states that can be reached in one step from a state, with the cost of each step
   * @param isGoal test for whether a state is a goal state
   * @param <S> the state class
   * @return the cheapest route, or a route with an empty path and cost -1 if no goal state can be reached
   */
  public static <S> Route<S> dijkstra(final S start, final Function<S, Map<S, Long>> next, final Predicate<S> isGoal) {
    Map<S, S> cameFrom = new HashMap<>();
    Map<S, Long> best = new HashMap<>();
    PriorityQueue<Map.Entry<S, Long>> queue = new PriorityQueue<>(Comparator.comparingLong(Map.Entry::getValue));
    best.put(start, 0L);
    queue.add(Map.entry(start, 0L));
    while (!queue.isEmpty()) {
      Map.Entry<S, Long> entry = queue.poll();
      S current = entry.getKey();
      long cost = entry.getValue();
      if (cost > best.get(current)) {
        // A cheaper way to this state has already been handled
        continue;
      }
      if (isGoal.test(current)) {
        return new Route<>(buildPath(start, current, cameFrom), cost);
      }
      for (Map.Entry<S, Long> step : next.apply(current).entrySet()) {
        long nextCost = cost + step.getValue();
        Long known = best.get(step.getKey());
        if (known == null || nextCost < known) {
          best.put(step.getKey(), nextCost);
          cameFrom.put(step.getKey(), current);
          queue.add(Map.entry(step.getKey(), nextCost));
        }
      }
    }
    return new Route<>(List.of(), -1);
  }

  private static <S> List<S> buildPath(final S start, final S goal, final Map<S, S> cameFrom) {
    LinkedList<S> path = new LinkedList<>();
    S state = goal;
    while (!state.equals(start)) {
      path.addFirst(state);
      state = cameFrom.get(state);
    }
    path.addFirst(start);
    return path;
  }

  /**
   * A route found by a search.
   *
   * @param path the states from start to goal, both included. Empty if no route was found
   * @param cost the total cost of the route, or -1 if no route was found
   * @param <S> the state class
   */
  public record Route<S>(List<S> path, long cost) {
  }

  /**
   * Provides the characters of a text as an array of Character objects. This is the form needed to sort the
   * characters in an order of your own choice, which is not possible with a plain char array:
   * <pre>
   *   Character[] chars = Helper.getCharacterArray("groovy");
   *   String order = "rvbgyo";
   *   Arrays.sort(chars, Comparator.comparingInt(order::indexOf));   // r, v, g, y, o, o
   * </pre>
   *
   * @param text the text to take the characters from
   * @return the characters of the text in the same order as in the text
   */
  public static Character[] getCharacterArray(String text) {
    Character[] array = new Character[text.length()];
    for (int i = 0; i < array.length; i++) {
      array[i] = text.charAt(i);
    }
    return array;
  }

  /**
   * Splits input lines into blocks, where the blocks are separated by one or more blank lines.
   *
   * @param lines the input lines
   * @return the blocks of lines, without the blank lines
   */
  public static List<List<String>> blocks(final List<String> lines) {
    List<List<String>> blocks = new ArrayList<>();
    List<String> block = new ArrayList<>();
    for (String line : lines) {
      if (line.isBlank()) {
        if (!block.isEmpty()) {
          blocks.add(block);
          block = new ArrayList<>();
        }
      }
      else {
        block.add(line);
      }
    }
    if (!block.isEmpty()) {
      blocks.add(block);
    }
    return blocks;
  }

  /**
   * Splits a list into groups of a fixed size. Example: [1, 2, 3, 4, 5, 6] with size 2 gives [1, 2], [3, 4], [5, 6]
   *
   * @param list the list to split
   * @param size the number of items in each group
   * @param <T> the item class
   * @return the groups
   * @throws IllegalArgumentException if the list can not be split into groups of equal size
   */
  public static <T> List<List<T>> chunk(final List<T> list, final int size) {
    if (size < 1 || list.size() % size != 0) {
      throw new IllegalArgumentException("A list of " + list.size() + " items can not be split into groups of " + size);
    }
    List<List<T>> chunks = new ArrayList<>();
    for (int i = 0; i < list.size(); i += size) {
      chunks.add(new ArrayList<>(list.subList(i, i + size)));
    }
    return chunks;
  }

  /**
   * Provides every group of consecutive items of a fixed size.
   * Example: [1, 2, 3, 4] with size 2 gives [1, 2], [2, 3], [3, 4]
   *
   * @param list the list to take groups from
   * @param size the number of items in each group
   * @param <T> the item class
   * @return the groups, which is an empty list if the list is shorter than the size
   */
  public static <T> List<List<T>> slidingWindow(final List<T> list, final int size) {
    List<List<T>> windows = new ArrayList<>();
    for (int i = 0; i + size <= list.size(); i++) {
      windows.add(new ArrayList<>(list.subList(i, i + size)));
    }
    return windows;
  }

  /**
   * Calculates the area enclosed by a polygon (the shoelace formula). The corners are treated as points without
   * size. Use {@link #polygonCells} to count the cells of a grid covered by a polygon drawn from cell to cell.
   *
   * @param corners the corners of the polygon in the order they are connected, clockwise or counterclockwise
   * @return the enclosed area multiplied by 2, since the area of a polygon with integer corners can end in .5
   */
  public static long polygonDoubleArea(final List<Matrix.Location> corners) {
    long sum = 0;
    for (int i = 0; i < corners.size(); i++) {
      Matrix.Location a = corners.get(i);
      Matrix.Location b = corners.get((i + 1) % corners.size());
      sum += (long) a.col() * b.row() - (long) a.row() * b.col();
    }
    return Math.abs(sum);
  }

  /**
   * Counts the cells of a grid covered by a polygon drawn from cell to cell, with the cells of the border included
   * (the shoelace formula combined with Pick's theorem).
   *
   * @param corners the corner cells of the polygon in the order they are connected, clockwise or counterclockwise
   * @return the number of cells on the border and inside the polygon
   */
  public static long polygonCells(final List<Matrix.Location> corners) {
    return (polygonDoubleArea(corners) + polygonBorderCells(corners)) / 2 + 1;
  }

  /**
   * Counts the cells on the border of a polygon drawn from cell to cell.
   *
   * @param corners the corner cells of the polygon in the order they are connected, clockwise or counterclockwise
   * @return the number of cells on the border
   */
  public static long polygonBorderCells(final List<Matrix.Location> corners) {
    long border = 0;
    for (int i = 0; i < corners.size(); i++) {
      Matrix.Location a = corners.get(i);
      Matrix.Location b = corners.get((i + 1) % corners.size());
      border += BigInteger.valueOf(Math.abs(a.row() - b.row())).gcd(BigInteger.valueOf(Math.abs(a.col() - b.col())))
          .longValue();
    }
    return border;
  }

  /**
   * Finds the smallest number that is not negative and gives each of the stated remainders when divided by the
   * corresponding divisor (the Chinese remainder theorem).
   * Example: remainders [2, 3, 2] and divisors [3, 5, 7] gives 23, since 23 % 3 = 2, 23 % 5 = 3 and 23 % 7 = 2.
   * All such numbers are this number plus a multiple of the product of the divisors.
   *
   * @param remainders the remainder for each divisor
   * @param divisors the divisors, where no two divisors may have a common factor
   * @return the smallest number that gives all the remainders
   * @throws ArithmeticException if two divisors have a common factor
   */
  public static BigInteger chineseRemainder(final List<Long> remainders, final List<Long> divisors) {
    BigInteger product = BigInteger.ONE;
    for (long divisor : divisors) {
      product = product.multiply(BigInteger.valueOf(divisor));
    }
    BigInteger solution = BigInteger.ZERO;
    for (int i = 0; i < divisors.size(); i++) {
      BigInteger divisor = BigInteger.valueOf(divisors.get(i));
      BigInteger others = product.divide(divisor);
      solution = solution.add(BigInteger.valueOf(remainders.get(i)).multiply(others).multiply(others.modInverse(divisor)));
    }
    return solution.mod(product);
  }

}
