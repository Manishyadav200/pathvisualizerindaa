// ================================================================
// AlgoBFS.java — Breadth First Search Algorithm
//
// HOW IT WORKS:
//   Uses a QUEUE (FIFO — First In First Out)
//   Explores all nodes at distance 1, then distance 2, etc.
//   Like ripples spreading in water — layer by layer
//
// GUARANTEES shortest path on UNWEIGHTED grids
// Does NOT consider cell weights (orange cells)
//
// Time Complexity  : O(V + E)
// Space Complexity : O(V)
// ================================================================

import java.util.*;

public class AlgoBFS {

    // Main method — runs BFS and returns visited nodes in order
    public static List<Node> run(Node[][] grid, Node start, Node end) {

        List<Node> visitedOrder = new ArrayList<>(); // nodes in order they were visited

        // QUEUE — FIFO: add to back, take from front
        Queue<Node> queue = new LinkedList<>();

        // Mark start node and add to queue
        start.isVisited = true;
        start.distance  = 0;
        queue.add(start);

        while (!queue.isEmpty()) {

            Node current = queue.poll(); // take from FRONT of queue

            if (current.isWall) continue;   // skip wall cells
            visitedOrder.add(current);      // mark as visited

            if (current == end) return visitedOrder; // FOUND the end!

            // Check all 4 neighbors: UP, DOWN, LEFT, RIGHT
            for (Node neighbor : getNeighbors(current, grid)) {
                if (!neighbor.isVisited && !neighbor.isWall) {
                    neighbor.isVisited    = true;
                    neighbor.previousNode = current; // remember how we got here
                    queue.add(neighbor);             // explore it later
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
