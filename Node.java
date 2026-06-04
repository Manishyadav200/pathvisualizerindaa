// ================================================================
// Node.java — Represents ONE cell in the grid
// Every cell you see on screen is a Node object
// ================================================================

public class Node {

    public int row, col;           // position in grid

    public boolean isStart   = false; // green cell
    public boolean isEnd     = false; // red cell
    public boolean isWall    = false; // black cell (blocked)
    public boolean isWeight  = false; // orange cell (costs more)
    public boolean isVisited = false; // already explored?

    public int    distance   = Integer.MAX_VALUE; // cost from start (infinity = not reached)
    public int    weight     = 1;                 // 1 = normal, 5 = weighted cell
    public double heuristic  = 0;                 // used by A* (estimated distance to end)
    public double fScore     = Double.MAX_VALUE;  // used by A* (fScore = distance + heuristic)

    public Node previousNode = null; // which node came before this in the path

    // Constructor
    public Node(int row, int col) {
        this.row = row;
        this.col = col;
    }

    // Reset: clears search data before running a new algorithm
    // Keeps walls and weights intact
    public void reset() {
        isVisited    = false;
        distance     = Integer.MAX_VALUE;
        heuristic    = 0;
        fScore       = Double.MAX_VALUE;
        previousNode = null;
    }
}
