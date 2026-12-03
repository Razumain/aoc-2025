package com.aaasec.aoc2025.utils;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

/**
 * Examples of how to use {@link PatternString} to show where things are along a line when logging.
 */
@Slf4j
class PatternStringExamplesTest {

  /**
   * The basic operations.
   */
  @Test
  void setCharactersByPosition() {

    // A pattern string has a fixed length and starts as all spaces
    PatternString line = new PatternString(10);
    Assertions.assertEquals("          ", line.toString());

    // fill replaces every character
    line.fill('.');
    log.info("After fill:         {}", line);
    Assertions.assertEquals("..........", line.toString());

    // setChar replaces the character at one position, where position 0 is the first character
    line.setChar(2, '#');
    line.setChar(9, '#');
    log.info("After setChar:      {}", line);
    Assertions.assertEquals("..#......#", line.toString());

    // setIndexChar writes a number as one character: 0 to 9 as digits and 10 and up as letters
    line.setIndexChar(4, 7);
    line.setIndexChar(5, 10);
    line.setIndexChar(6, 35);
    log.info("After setIndexChar: {}", line);
    Assertions.assertEquals("..#.7az..#", line.toString());

    // A number that has no character is shown as *
    line.setIndexChar(0, 99);
    Assertions.assertEquals("*.#.7az..#", line.toString());

    // The length never changes, and a position beyond the end is an error
    Assertions.assertEquals(10, line.toString().length());
    Assertions.assertThrows(IllegalArgumentException.class, () -> line.setChar(10, '#'));
  }

  /**
   * How to show what a solution is doing, one line for each step.
   *
   * <p>Problem: Three robots move along a track with 20 positions. Each robot has a start position and a speed in
   * positions for each second, where a negative speed is a move to the left. A robot that leaves the track at one
   * end comes back in at the other end. Where are the robots after 5 seconds?</p>
   */
  @Test
  void showPositionsStepByStep() {
    int trackLength = 20;
    // Each robot is given as: start position, speed
    List<int[]> robots = List.of(
        new int[] { 2, 3 },
        new int[] { 10, -4 },
        new int[] { 19, 1 }
    );

    String lastLine = "";
    for (int second = 0; second <= 5; second++) {
      PatternString track = new PatternString(trackLength);
      track.fill('.');
      for (int robot = 0; robot < robots.size(); robot++) {
        int start = robots.get(robot)[0];
        int speed = robots.get(robot)[1];
        // floorMod keeps the position on the track when the robot passes either end
        int position = Math.floorMod(start + speed * second, trackLength);
        // Mark the position with the number of the robot
        track.setIndexChar(position, robot);
      }
      log.info("Second {}: {}", second, track);
      lastLine = track.toString();
    }

    // After 5 seconds: robot 0 is at 2 + 15 = 17, robot 1 is at 10 - 20 = -10 which wraps to 10,
    // and robot 2 is at 19 + 5 = 24 which wraps to 4
    Assertions.assertEquals("....2.....1......0..", lastLine);
  }

}
