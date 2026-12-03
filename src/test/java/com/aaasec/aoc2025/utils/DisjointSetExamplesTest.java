package com.aaasec.aoc2025.utils;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Examples of how to use {@link DisjointSet} to find out which items belong together in groups, when the input
 * states which items are connected two at a time.
 */
@Slf4j
class DisjointSetExamplesTest {

  /** The computers of a network. The position in the list is the number of the computer in the disjoint set. */
  public static final List<String> COMPUTERS = List.of("ada", "bob", "cy", "dan", "eve", "fay");

  /**
   * The basic operations, with items that are plain numbers.
   */
  @Test
  void combineItemsIntoGroups() {

    // Five items numbered 0 to 4. At start every item is a group of its own.
    DisjointSet groups = new DisjointSet(5);
    log.info("At start there are {} groups with the sizes {}", groups.getSetSizes().size(), groups.getSetSizes());
    Assertions.assertEquals(List.of(1, 1, 1, 1, 1), groups.getSetSizes());

    // Stating that two items belong together merges their groups
    groups.combineSets(0, 1);
    groups.combineSets(3, 4);
    log.info("After combining 0 with 1 and 3 with 4, the group sizes are {}", groups.getSetSizes());
    Assertions.assertEquals(3, groups.getSetSizes().size());

    // Combining 1 and 4 merges the whole group of 1 with the whole group of 4
    groups.combineSets(1, 4);
    log.info("After combining 1 with 4, the group sizes are {}", groups.getSetSizes());
    Assertions.assertEquals(List.of(4, 1), groups.getSetSizes());
    Assertions.assertEquals(4, groups.getBiggestSetSize());

    // Combining two items that already are in the same group changes nothing
    groups.combineSets(0, 3);
    Assertions.assertEquals(List.of(4, 1), groups.getSetSizes());

    // Two items are in the same group if they have the same root
    boolean zeroAndThree = groups.findRoot(0).index == groups.findRoot(3).index;
    boolean zeroAndTwo = groups.findRoot(0).index == groups.findRoot(2).index;
    log.info("0 and 3 in the same group: {}. 0 and 2 in the same group: {}", zeroAndThree, zeroAndTwo);
    Assertions.assertTrue(zeroAndThree);
    Assertions.assertFalse(zeroAndTwo);
  }

  /**
   * How to use the disjoint set when the items have names, by using the position of each name in a list as its
   * number.
   *
   * <p>Problem: Each line states that two computers are connected with a cable. Computers that are connected,
   * directly or through other computers, form a network. How many networks are there, how many computers are in
   * the biggest network, and which computers are in each network? Are ada and cy in the same network?</p>
   */
  @Test
  void findNetworks() {
    List<String> cables = List.of("ada-bob", "dan-eve", "bob-cy");

    DisjointSet networks = new DisjointSet(COMPUTERS.size());
    for (String cable : cables) {
      String[] names = cable.split("-");
      // indexOf translates the name of a computer to its number
      networks.combineSets(COMPUTERS.indexOf(names[0]), COMPUTERS.indexOf(names[1]));
    }

    int numberOfNetworks = networks.getSetSizes().size();
    log.info("There are {} networks with the sizes {}. The biggest has {} computers", numberOfNetworks,
        networks.getSetSizes(), networks.getBiggestSetSize());
    Assertions.assertEquals(3, numberOfNetworks);
    Assertions.assertEquals(3, networks.getBiggestSetSize());

    // getDisjointSets gives the items of every group. The index of a node is the number of the item,
    // which is translated back to the name of the computer.
    List<String> networksAsText = new ArrayList<>();
    for (Map.Entry<Integer, List<DisjointSet.Node>> group : networks.getDisjointSets().entrySet()) {
      List<String> names = new ArrayList<>();
      for (DisjointSet.Node node : group.getValue()) {
        names.add(COMPUTERS.get(node.index));
      }
      log.info("Network with root {}: {}", COMPUTERS.get(group.getKey()), names);
      networksAsText.add(names.toString());
    }
    Assertions.assertTrue(networksAsText.contains("[ada, bob, cy]"));
    Assertions.assertTrue(networksAsText.contains("[dan, eve]"));
    Assertions.assertTrue(networksAsText.contains("[fay]"));

    // ada and cy have no cable between them, but are connected through bob
    boolean adaAndCy = sameNetwork(networks, "ada", "cy");
    boolean adaAndDan = sameNetwork(networks, "ada", "dan");
    log.info("ada and cy in the same network: {}. ada and dan in the same network: {}", adaAndCy, adaAndDan);
    Assertions.assertTrue(adaAndCy);
    Assertions.assertFalse(adaAndDan);
  }

  private boolean sameNetwork(DisjointSet networks, String first, String second) {
    return networks.findRoot(COMPUTERS.indexOf(first)).index == networks.findRoot(COMPUTERS.indexOf(second)).index;
  }

  /**
   * How to find the moment when everything becomes connected.
   *
   * <p>Problem: The cables are installed one at a time in the order of the list. After which cable are all
   * computers in one single network? How many of the cables before that were not needed, because they connected
   * two computers that already were in the same network?</p>
   */
  @Test
  void connectUntilAllAreInOneGroup() {
    List<String> cables = List.of("ada-bob", "dan-eve", "bob-cy", "cy-ada", "eve-fay", "fay-ada", "bob-dan");

    DisjointSet networks = new DisjointSet(COMPUTERS.size());
    int cablesInstalled = 0;
    int cablesNotNeeded = 0;

    for (String cable : cables) {
      String[] names = cable.split("-");
      int first = COMPUTERS.indexOf(names[0]);
      int second = COMPUTERS.indexOf(names[1]);

      // Test before combining if the cable connects two computers that already are in the same network
      boolean alreadyConnected = networks.findRoot(first).index == networks.findRoot(second).index;
      if (alreadyConnected) {
        cablesNotNeeded++;
      }
      networks.combineSets(first, second);
      cablesInstalled++;

      int numberOfNetworks = networks.getSetSizes().size();
      log.info("Cable {} ({}): already connected {}, networks after the cable: {}", cablesInstalled, cable,
          alreadyConnected, numberOfNetworks);
      if (numberOfNetworks == 1) {
        break;
      }
    }

    log.info("All computers are in one network after cable {}. Cables not needed: {}", cablesInstalled,
        cablesNotNeeded);
    Assertions.assertEquals(6, cablesInstalled);
    Assertions.assertEquals(1, cablesNotNeeded);

    // When everything is in one group, the root node of any item holds the size of the whole group
    Assertions.assertEquals(COMPUTERS.size(), networks.findRoot(0).size);
  }

}
