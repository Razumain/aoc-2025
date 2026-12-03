package com.aaasec.aoc2025.utils;


import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Scratch code that is kept for reference and is not finished.
 */
public class Slask {

  /**
   * Lists every path from one node to another node in a network, where no path visits the same node twice.
   *
   * <p>Known problems: when a node has more than one connection onwards, the paths created for the second and later
   * connections also hold the node of the first connection, which is wrong. The function fails if a node that is
   * reached has no entry in the connections map. The number of paths grows very fast with the size of the network,
   * and the number of paths found so far is printed to the console in every round. To count the paths between two
   * nodes, count with memoization instead of listing the paths.</p>
   *
   * @param startId the node where all paths start
   * @param endId the node where all paths end
   * @param connectionsMap the nodes that can be reached directly from each node
   * @return the paths that reach the end node
   */
  public static List<Path> getAllPaths(final String startId, final String endId, final Map<String, List<String>> connectionsMap) {

    List<Path> pathList = new ArrayList<>();
    final List<String> initCons = connectionsMap.get(startId);
    for (String con : initCons) {
      Path path = new Path();
      List<String> nodes = new ArrayList<>();
      nodes.add(startId);
      nodes.add(con);
      path.nodes = nodes;
      path.start = startId;
      path.end = con;
      pathList.add(path);
    }

    boolean done = false;
    while (!done) {
      boolean newNodes = false;
      List<Path> newPaths = new ArrayList<>();
      for(Path path : pathList) {
        final String last = path.nodes.getLast();
        final List<String> nextNodes = connectionsMap.get(last);
        boolean extendedCurrentPath = false;
        for (final String nextNode : nextNodes) {
          List<String> currentPathNodes = path.nodes;
          if (nextNode.equals(endId)) {
            path.nodes.add(nextNode);
            path.end = nextNode;
            // This path is done. It reached out and need no more paths
            break;
          }
          if (path.nodes.contains(nextNode)) {
            // This node already exist. Skip
            continue;
          }
          if (!extendedCurrentPath) {
            path.nodes.add(nextNode);
            path.end = nextNode;
            extendedCurrentPath = true;
            newNodes = true;
            continue;
          }
          Path newPath = path.clone();
          newPath.nodes.add(nextNode);
          newPath.end = nextNode;
          newPaths.add(newPath);
          newNodes = true;
        }
      }
      pathList.addAll(newPaths);
      System.out.println(String.format("Pathcount %s",pathList.size()) );
      done = !newNodes;
    }
    return pathList.stream().filter(p -> p.end.equals(endId)).toList();

  }

  /**
   * A path through a network.
   */
  public static class Path{
    public List<String> nodes;
    public String start;
    public String end;

    public Path clone() {
      Path newPath = new Path();
      newPath.nodes = new ArrayList<>(nodes);
      newPath.start = start;
      newPath.end = end;
      return newPath;
    }

  }


}
