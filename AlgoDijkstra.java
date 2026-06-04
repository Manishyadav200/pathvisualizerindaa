// ================================================================
// AlgoDijkstra.java — Dijkstra's Shortest Path Algorithm
//
// HOW IT WORKS:
//   Uses a PRIORITY QUEUE sorted by distance
//   Always picks the node with SMALLEST total distance first
//   Updates neighbor distances if a shorter path is found
//
// GUARANTEES shortest path on WEIGHTED grids
// Orange cells cost 5x more — Dijkstra respects this
//
// Time Complexity  : O((V + E) log V)
// Space Complexity : O(V)
// ================================================================

import java.util.*;

public class AlgoDijkstra {

    // Main method — runs Dijkstra and returns visited nodes in order
    public static List<Node> run(Node[][] grid, Node start, Node end) {

        List<Node> visitedOrder = new ArrayList<>();

        // PriorityQueue: automatically sorts nodes by distance (smallest first)
        PriorityQueue<Node> pq = new PriorityQueue<>(
            Comparator.comparingInt(n -> n.distance)
        );

        // Start node has distance 0
        start.distance = 0;
        pq.add(start);

        while (!pq.isEmpty()) {

            Node current = pq.poll(); // always picks SMALLEST distance node

            if (current.isWall || current.isVisited) continue;
            current.isVisited = true;
            visitedOrder.add(current);

            if (current == end) return visitedOrder; // FOUND the end!

            // Update distances of all 4 neighbors
            for (Node neighbor : getNeighbors(current, grid)) {
                if (neighbor.isVisited || neighbor.isWall) continue;

                // New distance = current node distance + cost to enter neighbor
                // neighbor.weight = 1 for normal cell, 5 for weighted (orange) cell
                int newDist = current.distance + neighbor.weight;

                // Only update if we found a SHORTER path to this neighbor
                if (newDist < neighbor.distance) {
                    neighbor.distance     = newDist;
                    neighbor.previousNode = current;
                    pq.add(neighbor); // re-add with updated (lower) distance
                }
            }
        }

        return visitedOrder; // end not reachable
    }

    // Returns valid UP/DOWN/LEFT/RIGHT neighbors of a node
    static List<Node> getNeighbors(Node node, Node[][] grid) {
        List<Node> neighbors = new ArrayList<>();
        int r = node.row, c = node.col;
        int ROWS = grid.length, COLS = grid[0].length;

        if (r > 0)        neighbors.add(grid[r-1][c]); // UP
        if (r < ROWS - 1) neighbors.add(grid[r+1][c]); // DOWN
        if (c > 0)        neighbors.add(grid[r][c-1]); // LEFT
        if (c < COLS - 1) neighbors.add(grid[r][c+1]); // RIGHT

        return neighbors;
    }
}
