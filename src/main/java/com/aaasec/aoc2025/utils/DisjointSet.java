package com.aaasec.aoc2025.utils;

import lombok.AllArgsConstructor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Keeps track of which items belong together in groups, when the items are joined two at a time.
 *
 * <p>The items are numbered from 0. At start every item is a group of its own. Each call to
 * {@link #combineSets(int, int)} states that two items belong together, which merges the groups of the two items into
 * one group. At any time you can ask how many groups there are, how big they are and which items they hold.</p>
 *
 * <p>Typical use: the input lists connections ("A is connected to B") and the question is how many separate
 * networks there are, how big the biggest network is, or whether two items are connected through any chain of
 * connections.</p>
 *
 * <p>Example:</p>
 * <pre>
 *   DisjointSet groups = new DisjointSet(5);   // items 0, 1, 2, 3, 4 in five groups
 *   groups.combineSets(0, 1);                  // groups: {0, 1} {2} {3} {4}
 *   groups.combineSets(3, 4);                  // groups: {0, 1} {2} {3, 4}
 *   groups.combineSets(1, 4);                  // groups: {0, 1, 3, 4} {2}
 *   groups.getSetSizes();                      // [4, 1]
 *   groups.getBiggestSetSize();                // 4
 * </pre>
 *
 * <p>Every group has one item acting as its root, which is the identity of the group. Two items are in the same group
 * if {@link #findRoot(int)} gives the same root for both. The class is also known as union-find. It stays fast for
 * large inputs by using path compression and union by size.</p>
 */
public class DisjointSet {

  /** All items, where the position in the array is the number of the item */
  Node[] nodes;

  /**
   * Creates a disjoint set where every item is a group of its own.
   *
   * @param numberOfNodes the number of items, which get the numbers 0 to numberOfNodes - 1
   */
  public DisjointSet(int numberOfNodes) {
    this.nodes = new Node[numberOfNodes];
    // register each node as its own group of size 1
    for (int i = 0; i < numberOfNodes; i++) {
      nodes[i] = new Node(i, i, 1);
    }
  }

  /**
   * Finds the root of the group that an item belongs to. The root is the item that identifies the group, so two items
   * are in the same group exactly when they have the same root:
   * <pre>
   *   boolean sameGroup = groups.findRoot(a).index == groups.findRoot(b).index;
   * </pre>
   *
   * <p>The size field of the returned root node holds the number of items in the group. The size field of a node
   * that is not a root is not kept up to date and must not be used.</p>
   *
   * <p>This method uses path compression to optimize future calls by making nodes point directly to the root.</p>
   *
   * @param nodeIdx the number of the item to find the root for
   * @return the root node of the group that holds the item
   */
  public Node findRoot(int nodeIdx) {
    Node node = nodes[nodeIdx];
    if (node.parent != nodeIdx) {
      Node root = findRoot(node.parent);
      node.parent = root.index;   // path compression
      return root;
    } else {
      return node;
    }
  }

  /**
   * States that two items belong together, which merges the group of the first item and the group of the second item
   * into one group. All items of both groups are in the same group after this call. If the two items are already in
   * the same group, nothing happens.
   *
   * <p>Uses union by size strategy to attach the smaller group to the larger group to keep the structure
   * efficient.</p>
   *
   * @param firstIndex the number of the first item
   * @param secondIndex the number of the second item
   */
  public void combineSets(int firstIndex, int secondIndex) {
    Node firstRoot = findRoot(firstIndex);
    Node secondRoot = findRoot(secondIndex);
    if (firstRoot.index == secondRoot.index) {
      // nodes are already in the same group
      return;
    }

    Node smallestGroupRoot;
    Node largestGroupRoot;

    if (firstRoot.size < secondRoot.size) {
      smallestGroupRoot = firstRoot;
      largestGroupRoot = secondRoot;
    } else {
      smallestGroupRoot = secondRoot;
      largestGroupRoot = firstRoot;
    }

    // Join sets (add the smallest set to the largest set)
    nodes[smallestGroupRoot.index].parent = largestGroupRoot.index;
    nodes[largestGroupRoot.index].size += nodes[smallestGroupRoot.index].size;
  }

  /**
   * Provides the size of every group. The number of groups is the size of the returned list.
   *
   * @return the number of items in each group, ordered by the number of the root item of the group
   */
  public List<Integer> getSetSizes() {
    List<Integer> sizes = new ArrayList<>();
    for (int i = 0; i < nodes.length; i++) {
      if (nodes[i].parent == i) {
        sizes.add(nodes[i].size);
      }
    }
    return sizes;
  }


  /**
   * Provides the number of items in the biggest group.
   *
   * @return the size of the biggest group
   */
  public int getBiggestSetSize() {
    int max = 0;
    for (int i = 0; i < nodes.length; i++) {
      if (nodes[i].parent == i && nodes[i].size > max) {
        max = nodes[i].size;
      }
    }
    return max;
  }

  /**
   * Provides the root item of every group. The number of groups is the size of the returned list.
   *
   * @return the numbers of the items that are roots, in ascending order
   */
  public List<Integer> getRootNodes() {
    List<Integer> result = new ArrayList<>();
    for (int i = 0; i < nodes.length; i++) {
      if (findRoot(nodes[i].index).index == i) {
        result.add(i);
      }
    }
    return result;
  }

  /**
   * Provides all groups with the items they hold. Use the index field of each node to get the number of the item.
   *
   * @return a map with one entry for each group, where the key is the number of the root item of the group and the
   *         value is all nodes of the group, the root included
   */
  public Map<Integer, List<Node>> getDisjointSets() {
    Map<Integer, List<Node>> result = new HashMap<>();

    for (Node node : nodes) {
      Node root = findRoot(node.index);  // also does path compression
      result.computeIfAbsent(root.index, k -> new ArrayList<>())
          .add(node);
    }

    return result;
  }

  /**
   * An item and its place in the group it belongs to.
   */
  @AllArgsConstructor
  public final class Node{
    // The immediate parent node index of this node
    public int parent;
    // The index of this node
    public int index;
    // The count of this node and subordinate nodes that chain to this node
    public int size;
  }
}
