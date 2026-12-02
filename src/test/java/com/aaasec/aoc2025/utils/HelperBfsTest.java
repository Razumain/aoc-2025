package com.aaasec.aoc2025.utils;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Shows how {@link Helper#bfs} solves problems of the same kind as day 10 2025.
 *
 * <p>Part 1: Each line describes a machine with a row of lights that are all off at start. The first item is the
 * light pattern to reach, where # is on. Each item in parentheses is a button that toggles the lights with the listed
 * positions. The task is to find the fewest button presses that produce the pattern. The item in braces is not
 * used.</p>
 *
 * <p>Part 2: The item in braces holds the target values of a set of counters that all start at 0. Each button now
 * increases the counters with the listed positions by 1. The task is to find the fewest button presses that give
 * every counter exactly its target value. The light pattern is not used.</p>
 */
@Slf4j
class HelperBfsTest {

  /** Made up machines in the same format as the puzzle input */
  public static final List<String> INPUT = List.of(
      "[.##.] (0,1) (0,2) (1,3) (2,3) (3) {4,2,7,5}",
      "[#...#] (0,1,2) (2,3) (1,3,4) (0,4) (1,2) {3,9,1,6,2}",
      "[#.##.#] (0,5) (1,2,3) (2,4) (0,1) (3,4,5) (1) {8,3,5,1,7,4}"
  );

  /** The fewest presses for each machine above */
  public static final List<Integer> EXPECTED = List.of(2, 1, 3);

  /** The example machines of the puzzle, used for part 2 */
  public static final List<String> INPUT_PART2 = List.of(
      "[.##.] (3) (1,3) (2) (2,3) (0,2) (0,1) {3,5,4,7}",
      "[...#.] (0,2,3,4) (2,3) (0,4) (0,1,2) (1,2,3,4) {7,5,12,7,2}",
      "[.###.#] (0,1,2,3,4) (0,3,4) (0,1,2,4,5) (1,2) {10,11,11,5,10,5}"
  );

  /** The fewest presses for each part 2 machine according to the puzzle */
  public static final List<Integer> EXPECTED_PART2 = List.of(10, 12, 11);

  /**
   * A machine where the lights are stored as bits in an integer. Bit n is set if light n is on.
   *
   * @param target the light pattern to reach
   * @param buttons the lights toggled by each button
   */
  record Machine(int target, List<Integer> buttons) {
  }

  @Test
  void fewestButtonPresses() {

    for (int i = 0; i < INPUT.size(); i++) {
      Machine machine = parse(INPUT.get(i));
      // The number of lights, only used for showing light states as patterns in the log
      int width = INPUT.get(i).indexOf(']') - 1;

      log.info("--- Part 1, machine {}: {}", i + 1, INPUT.get(i));
      log.info("Target lights: {} = {}", machine.target(), pattern(machine.target(), width));
      for (int b = 0; b < machine.buttons().size(); b++) {
        log.info("Button {} toggles: {} = {}", b, machine.buttons().get(b), pattern(machine.buttons().get(b), width));
      }

      // The state is the current lights. Start with all lights off (0).
      // From any state, each button leads to a new state where the lights of that button are flipped (xor).
      // The goal is the state where the lights equal the target pattern.
      List<Integer> path = Helper.bfs(
          0,
          lights -> machine.buttons().stream().map(button -> lights ^ button).toList(),
          lights -> lights == machine.target());

      // The path holds every state from start to goal, so the number of presses is one less than its size
      int presses = path.size() - 1;
      log.info("Path found by bfs: {} which is {} presses", path, presses);
      int expected = EXPECTED.get(i);
      Assertions.assertEquals(expected, presses);

      // The button pressed in each step is the difference between two consecutive states
      List<Integer> pressed = new ArrayList<>();
      for (int step = 1; step < path.size(); step++) {
        int toggle = path.get(step - 1) ^ path.get(step);
        int button = machine.buttons.indexOf(toggle);
        pressed.add(button);
        log.info("Press {}: lights {} = {} -> {} = {}, toggle value {} is button {}", step,
            path.get(step - 1), pattern(path.get(step - 1), width),
            path.get(step), pattern(path.get(step), width), toggle, button);
      }
      log.info("Buttons pressed: {}", pressed);
      Assertions.assertEquals(presses, pressed.size());

      // Cross-check against trying every combination of buttons
      int bruteForcePresses = bruteForce(machine);
      log.info("Fewest presses by trying every combination: {}", bruteForcePresses);
      Assertions.assertEquals(bruteForcePresses, presses);
    }
  }

  @Test
  void fewestButtonPressesForCounters() {

    for (int i = 0; i < INPUT_PART2.size(); i++) {

      // --- Step 1: Read the machine ---
      // Example line: [.##.] (3) (1,3) (2) (2,3) (0,2) (0,1) {3,5,4,7}
      String[] items = INPUT_PART2.get(i).split(" ");

      // The last item holds the value each counter must reach.
      // Example: {3,5,4,7} gives target = [3, 5, 4, 7]
      List<Integer> target = toIntegers(items[items.length - 1]);

      // Each item in parentheses is a button, listing the positions of the counters it increases.
      // Example: buttons = [[3], [1, 3], [2], [2, 3], [0, 2], [0, 1]]
      List<List<Integer>> buttons = new ArrayList<>();
      for (String item : items) {
        if (item.startsWith("(")) {
          buttons.add(toIntegers(item));
        }
      }

      log.info("--- Part 2, machine {}: {}", i + 1, INPUT_PART2.get(i));
      log.info("Target counters: {}", target);
      log.info("Buttons: {}", buttons);

      // --- Step 2: Define the start state ---
      // A state is the current value of every counter. All counters start at 0.
      // Example: start = [0, 0, 0, 0]
      List<Integer> start = new ArrayList<>();
      for (int counter = 0; counter < target.size(); counter++) {
        start.add(0);
      }

      log.info("Start state: {}", start);

      // --- Step 3: Search ---
      // bfs needs to know three things:
      //   1. where to start
      //   2. which states can be reached with one button press from a given state (see nextStates below)
      //   3. how to recognize the goal, which is the state where all counters equal the target
      List<List<Integer>> path = Helper.bfs(
          start,
          counters -> nextStates(counters, buttons, target),
          counters -> counters.equals(target));

      // --- Step 4: Read the result ---
      // The path holds every state from start to goal, so the number of presses is one less than its size.
      // Example: [0,0,0,0] -> [0,0,0,1] -> ... -> [3,5,4,7] is 11 states, which is 10 presses
      int presses = path.size() - 1;
      log.info("Path found by bfs has {} states which is {} presses", path.size(), presses);
      int expected = EXPECTED_PART2.get(i);
      Assertions.assertEquals(expected, presses);

      // --- Step 5: Find out how many times each button was pressed ---
      // Compare each state with the state before it. The counters that increased tell which button was pressed.
      // Example: [0,0,0,1] -> [0,1,0,2] increased counter 1 and 3, which is button [1, 3] at index 1
      int[] pressesPerButton = new int[buttons.size()];
      for (int step = 1; step < path.size(); step++) {
        List<Integer> before = path.get(step - 1);
        List<Integer> after = path.get(step);

        List<Integer> increasedCounters = new ArrayList<>();
        for (int counter = 0; counter < target.size(); counter++) {
          if (after.get(counter) > before.get(counter)) {
            increasedCounters.add(counter);
          }
        }

        int button = buttons.indexOf(increasedCounters);
        pressesPerButton[button]++;
        log.info("Press {}: counters {} -> {}, increased counters {} is button {}", step, before, after,
            increasedCounters, button);
      }
      log.info("Presses per button: {}", Arrays.toString(pressesPerButton));

      // Pressing each button that number of times, starting from all zeros, must give exactly the target
      List<Integer> counters = new ArrayList<>(start);
      for (int button = 0; button < buttons.size(); button++) {
        for (int counter : buttons.get(button)) {
          counters.set(counter, counters.get(counter) + pressesPerButton[button]);
        }
      }
      log.info("Counters after pressing each button that many times: {}", counters);
      Assertions.assertEquals(target, counters);
    }
  }

  /**
   * Provides the states that can be reached by pressing one button.
   *
   * @param counters the current value of every counter
   * @param buttons the counters increased by each button
   * @param target the value every counter must reach
   * @return one new state for each button that can be pressed without any counter passing its target
   */
  private List<List<Integer>> nextStates(List<Integer> counters, List<List<Integer>> buttons, List<Integer> target) {
    List<List<Integer>> nextStates = new ArrayList<>();

    for (List<Integer> button : buttons) {

      // Press the button on a copy of the current state. The current state must not be changed,
      // since the search has stored it and compares other states with it.
      List<Integer> next = new ArrayList<>(counters);
      for (int counter : button) {
        next.set(counter, next.get(counter) + 1);
      }

      // A counter can only be increased, never decreased. If any counter has passed its target, the target
      // can never be reached from this state, so the state is skipped. This is what keeps the search small.
      boolean passedTarget = false;
      for (int counter = 0; counter < target.size(); counter++) {
        if (next.get(counter) > target.get(counter)) {
          passedTarget = true;
        }
      }

      if (!passedTarget) {
        nextStates.add(next);
      }
    }
    return nextStates;
  }

  /**
   * Extracts the numbers of an input item as integers. Example: "(1,3)" gives [1, 3]
   */
  private List<Integer> toIntegers(String item) {
    List<Integer> numbers = new ArrayList<>();
    for (long number : Helper.unsignedNumbers(item)) {
      numbers.add((int) number);
    }
    return numbers;
  }

  /**
   * Shows a light state the way it is written in the input, with light 0 first. Example: 6 with 4 lights gives .##.
   */
  private String pattern(int lights, int width) {
    StringBuilder sb = new StringBuilder();
    for (int pos = 0; pos < width; pos++) {
      sb.append((lights & 1 << pos) != 0 ? '#' : '.');
    }
    return sb.toString();
  }

  private Machine parse(String line) {
    String[] items = line.split(" ");

    int target = 0;
    String pattern = items[0].substring(1, items[0].length() - 1);
    for (int pos = 0; pos < pattern.length(); pos++) {
      if (pattern.charAt(pos) == '#') {
        target |= 1 << pos;
      }
    }

    List<Integer> buttons = new ArrayList<>();
    for (String item : items) {
      if (item.startsWith("(")) {
        int button = 0;
        for (long pos : Helper.unsignedNumbers(item)) {
          button |= 1 << pos;
        }
        buttons.add(button);
      }
    }
    return new Machine(target, buttons);
  }

  /**
   * Pressing a button twice changes nothing, so each button is pressed at most once and every combination
   * of buttons can be tried.
   */
  private int bruteForce(Machine machine) {
    int best = -1;
    for (int combination = 0; combination < 1 << machine.buttons().size(); combination++) {
      int lights = 0;
      for (int b = 0; b < machine.buttons().size(); b++) {
        if ((combination & 1 << b) != 0) {
          lights ^= machine.buttons().get(b);
        }
      }
      if (lights == machine.target() && (best == -1 || Integer.bitCount(combination) < best)) {
        best = Integer.bitCount(combination);
      }
    }
    return best;
  }

}
