package com.aaasec.aoc2025.utils;

/**
 * A line of text with a fixed length, where single characters can be set by position. It starts as all spaces.
 *
 * <p>Typical use: showing where things are along a line or in a row when logging, to see what a solution is doing.
 * Each thing is marked at its position with a character, or with a number stating which thing it is.</p>
 *
 * <p>Example:</p>
 * <pre>
 *   PatternString line = new PatternString(10);
 *   line.fill('.');             // ..........
 *   line.setChar(2, '#');       // ..#.......
 *   line.setIndexChar(7, 3);    // ..#....3..
 * </pre>
 */
public class PatternString {

  /** The current text */
  private String pattern;
  /** The characters used for index 0, 1, 2 and so on in {@link #setIndexChar(int, int)} */
  private static final String INDEX_CHAR = "0123456789abcdefghijklmnopqrstuvwxyzåäö";

  /**
   * Creates a pattern string filled with spaces.
   *
   * @param len the number of characters in the pattern string, which never changes
   */
  public PatternString(int len) {
    pattern = " ".repeat(len);
  }

  /**
   * Replaces the character at a position.
   *
   * @param pos the position of the character to replace, where 0 is the first character
   * @param c the character to put at the position
   * @throws IllegalArgumentException if the position is beyond the end of the pattern string
   */
  public void setChar(int pos, char c) {
    if (pos > pattern.length() -1) {
      throw new IllegalArgumentException("pos out of bounds: " + pos);
    }
    pattern =  pos == pattern.length() -1
        ? pattern.substring(0, pos) + c
        : pattern.substring(0, pos) + c + pattern.substring(pos + 1);
  }

  /**
   * Replaces the character at a position with a single character that represents a number. The numbers 0 to 9 are
   * shown as the digits 0 to 9, and the numbers 10 to 38 are shown as the letters a to z followed by å, ä and ö.
   * Any other number is shown as *. This makes it possible to mark up to 39 different things with one character each.
   *
   * @param pos the position of the character to replace, where 0 is the first character
   * @param index the number to show at the position
   * @throws IllegalArgumentException if the position is beyond the end of the pattern string
   */
  public void setIndexChar(int pos, int index) {
    if (index >= 0 && index < INDEX_CHAR.length()) {
      setChar(pos, INDEX_CHAR.charAt(index));
      return;
    }
    setChar(pos, '*');
  }

  /**
   * Replaces every character of the pattern string with the same character.
   *
   * @param c the character to fill the pattern string with
   */
  public void fill(char c) {
    int len = pattern.length();
    pattern = "";
    for (int i = 0; i < len; i++) {
      pattern += c;
    }
  }

  /**
   * Provides the current text of the pattern string.
   *
   * @return the text, which always has the length the pattern string was created with
   */
  public String toString() {
    return pattern;
  }

}
