// ================================================================
// AlgoAStar.java — A* (A-Star) Algorithm
//
// HOW IT WORKS:
//   Uses a PRIORITY QUEUE sorted by fScore
//   fScore = g(n) + h(n)
//     g(n) = actual cost from start to current node
//     h(n) = estimated cost from current node to end (heuristic)
//   Heuristic used: Manhattan Distance = |row diff| + |col diff|
//
// Smarter than Dijkstra because it knows the DIRECTION of the end
// Explores fewer unnecessary nodes
//
// GUARANTEES shortest path (with admissible heuristic)
//
// Time Complexity  : O((V + E) log V)
// Space Complexity : O(V)
// ================================================================

import java.util.*;

public class AlgoAStar {

    // Main method — runs A* and returns visited nodes in order
    public static List<Node> run(Node[][] grid, Node start, Node end) {

        List<Node> visitedOrder = new ArrayList<>();

        // openSet: nodes to be explored, sorted by fScore (lowest first)
        PriorityQueue<Node> openSet = new PriorityQueue<>(
            Comparator.comparingDouble(n -> n.fScore)
        );

        // closedSet: fully explored nodes — never revisit these
        Set<Node> closedSet = new HashSet<>();

        // Initialize start node
        start.distance = 0;
        start.heuristic = manhattan(start, end);     // h(start)
        start.fScore    = start.heuristic;            // f = 0 + h
        openSet.add(start);

        while (!openSet.isEmpty()) {

            Node current = openSet.poll(); // pick node with LOWEST fScore

            if (current.isWall || closedSet.contains(current)) continue;

            closedSet.add(current);
            current.isVisited = true;
            visitedOrder.add(current);

            if (current == end) return visitedOrder; // FOUND the end!

            for (Node neighbor : getNeighbors(current, grid)) {
                if (closedSet.contains(neighbor) || neighbor.isWall) continue;

                // g = actual cost to reach neighbor through current node
                int g = current.distance + neighbor.weight;

                // Only update if we found a better (shorter) path
                if (g < neighbor.distance) {
                    neighbor.distance     = g;                          // g(n)
                    neighbor.previousNode = current;
                    neighbor.heuristic    = manhattan(neighbor, end);   // h(n)
                    neighbor.fScore       = g + neighbor.heuristic;     // f = g + h
                    openSet.add(neighbor);
                }
            }
        }

        return visitedOrder; // end not reachable
    }

    // Manhattan Distance heuristic
    // = absolute row difference + absolute column difference
    // Called "Manhattan" because it counts city blocks (no diagonals)
    static double manhattan(Node a, Node b) {
        return Math.abs(a.row - b.row) + Math.abs(a.col - b.col);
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
