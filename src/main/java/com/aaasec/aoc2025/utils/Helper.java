package com.aaasec.aoc2025.utils;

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
 */
public class Helper {

  private static final Pattern SIGNED_NUMBER = Pattern.compile("-?\\d+");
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

  public static Character[] getCharacterArray(String text) {
    Character[] array = new Character[text.length()];
    for (int i = 0; i < array.length; i++) {
      array[i] = text.charAt(i);
    }
    return array;
  }

}
