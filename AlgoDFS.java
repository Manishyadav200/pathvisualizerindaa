// ================================================================
// AlgoDFS.java — Depth First Search Algorithm
//
// HOW IT WORKS:
//   Uses a STACK (LIFO — Last In First Out)
//   Goes as deep as possible in one direction, then backtracks
//   Like exploring a maze by always turning left first
//
// Does NOT guarantee shortest path
// Explores fewer nodes than BFS on average
//
// Time Complexity  : O(V + E)
// Space Complexity : O(V)
// ================================================================

import java.util.*;

public class AlgoDFS {

    // Main method — runs DFS and returns visited nodes in order
    public static List<Node> run(Node[][] grid, Node start, Node end) {

        List<Node> visitedOrder = new ArrayList<>();

        // STACK — LIFO: push to top, pop from top
        Deque<Node> stack = new ArrayDeque<>();

        // Mark start and push to stack
        start.isVisited = true;
        stack.push(start);

        while (!stack.isEmpty()) {

            Node current = stack.pop(); // take from TOP of stack

            if (current.isWall) continue;
            visitedOrder.add(current);

            if (current == end) return visitedOrder; // FOUND the end!

            // Get neighbors and reverse so visually goes in natural direction
            List<Node> neighbors = getNeighbors(current, grid);
            Collections.reverse(neighbors);

            for (Node neighbor : neighbors) {
                if (!neighbor.isVisited && !neighbor.isWall) {
                    neighbor.isVisited    = true;
                    neighbor.previousNode = current;
                    stack.push(neighbor); // push to TOP — explored next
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
