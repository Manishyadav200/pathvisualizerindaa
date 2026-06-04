// ================================================================
// Main.java — START FILE
// This is the file you RUN to start the project.
//
// This file contains:
//   - The window (JFrame)
//   - The grid (JPanels)
//   - All buttons and dropdowns
//   - Mouse drawing controls
//   - Animation logic
//   - Maze generator
//   - Calls AlgoBFS / AlgoDFS / AlgoDijkstra / AlgoAStar
//
// HOW TO COMPILE (in terminal):
//   javac Node.java AlgoBFS.java AlgoDFS.java AlgoDijkstra.java AlgoAStar.java Main.java
//
// HOW TO RUN (in terminal):
//   java Main
//
// OR just double-click run.bat
// ================================================================

// Swing — Java GUI library
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JComboBox;
import javax.swing.BorderFactory;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

// AWT — colors, layout, mouse events
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

// Java utilities — data structures
import java.util.List;
import java.util.ArrayList;

// ================================================================
// Main class — extends JFrame (so this IS the window)
// ================================================================
public class Main extends JFrame {

    // ── CONSTANTS ────────────────────────────────────────────────
    static final int ROWS      = 20;   // grid rows
    static final int COLS      = 40;   // grid columns
    static final int CELL_SIZE = 28;   // pixel size of each cell

    static final int START_ROW = 10, START_COL = 5;  // default start position
    static final int END_ROW   = 10, END_COL   = 34; // default end position

    // Cell colors
    static final Color C_EMPTY   = new Color(0x0F2438);  // background cell
    static final Color C_WALL    = new Color(0x374151);  // ⬛ #374151
    static final Color C_START   = new Color(0x00FF88);  // 🟢 #00FF88
    static final Color C_END     = new Color(0xFF4D6D);  // 🔴 #FF4D6D
    static final Color C_WEIGHT  = new Color(0xF59E0B);  // 🟧 #F59E0B
    static final Color C_VISITED = new Color(0x38BDF8);  // 🟦 #38BDF8
    static final Color C_PATH    = new Color(0xFDE047);  // 🟨 #FDE047

    // ── VARIABLES ────────────────────────────────────────────────
    Node[][]   grid;   // stores node DATA for every cell
    JPanel[][] cells;  // stores visual PANEL for every cell

    Node startNode, endNode; // references to start and end nodes

    boolean isRunning   = false; // is animation running?
    boolean isMousePressed = false;
    boolean isDragStart = false; // is user dragging start node?
    boolean isDragEnd   = false; // is user dragging end node?
    String  drawMode    = "wall"; // "wall" or "weight"

    JComboBox<String> algoDropdown;  // algorithm selector
    JComboBox<String> speedDropdown; // speed selector
    JLabel statusLabel;              // bottom status text

    // Stores all animation timers so we can cancel them
    java.util.List<javax.swing.Timer> timers = new ArrayList<>();

    // ================================================================
    // CONSTRUCTOR — builds the entire window when Main() is called
    // ================================================================
    public Main() {
        setTitle("Pathfinding Visualizer — DAA Project");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(0x0A192F));  // 🌑 #0A192F

        buildTopBar();    // Step 1: add control buttons at top
        buildGrid();      // Step 2: create the grid in center
        buildStatusBar(); // Step 3: add legend at bottom

        pack();                      // auto-size window
        setLocationRelativeTo(null); // center on screen
        setResizable(false);
        setVisible(true);            // show the window
    }

    // ================================================================
    // buildTopBar() — creates all buttons and dropdowns at the top
    // ================================================================
    void buildTopBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        bar.setBackground(new Color(0x061528));
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(0x00FF88)));

        // Title
        JLabel title = new JLabel("  PATHFINDER");
        title.setForeground(new Color(0, 210, 255));
        title.setFont(new Font("Monospaced", Font.BOLD, 16));
        bar.add(title);
        bar.add(sep());

        // Algorithm dropdown — selects which algorithm to run
        bar.add(lbl("Algorithm:"));
        algoDropdown = new JComboBox<>(new String[]{
            "BFS  — Breadth First",
            "DFS  — Depth First",
            "Dijkstra",
            "A*  (A-Star)"
        });
        styleBox(algoDropdown);
        bar.add(algoDropdown);

        // Speed dropdown — controls animation speed
        bar.add(lbl("Speed:"));
        speedDropdown = new JComboBox<>(new String[]{"Fast", "Medium", "Slow"});
        speedDropdown.setSelectedIndex(1); // Medium by default
        styleBox(speedDropdown);
        bar.add(speedDropdown);

        bar.add(sep());

        // Draw mode: Wall button
        bar.add(lbl("Draw:"));
        JButton wallBtn   = btn("Wall",   new Color(0, 150, 200)); // active by default
        JButton weightBtn = btn("Weight", new Color(30, 60, 90));

        wallBtn.addActionListener(e -> {
            drawMode = "wall";
            wallBtn.setBackground(new Color(0, 150, 200));   // highlight
            weightBtn.setBackground(new Color(30, 60, 90));
        });

        // Draw mode: Weight button
        weightBtn.addActionListener(e -> {
            drawMode = "weight";
            weightBtn.setBackground(new Color(255, 140, 0)); // highlight
            wallBtn.setBackground(new Color(30, 60, 90));
        });

        bar.add(wallBtn);
        bar.add(weightBtn);
        bar.add(sep());

        // Visualize button — runs the selected algorithm
        JButton vizBtn = btn("▶  Visualize", new Color(0, 210, 255));
        vizBtn.setForeground(Color.BLACK);
        vizBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        vizBtn.addActionListener(e -> startVisualization());
        bar.add(vizBtn);

        // Maze button — generates a random maze
        JButton mazeBtn = btn("⣿ Maze", new Color(150, 80, 220));
        mazeBtn.addActionListener(e -> generateMaze());
        bar.add(mazeBtn);

        bar.add(sep());

        // Clear Path — removes visited/path colors, keeps walls
        JButton cpBtn = btn("Clear Path", new Color(40, 70, 100));
        cpBtn.addActionListener(e -> clearPath());
        bar.add(cpBtn);

        // Clear Board — resets everything completely
        JButton cbBtn = btn("Clear Board", new Color(140, 30, 50));
        cbBtn.addActionListener(e -> clearBoard());
        bar.add(cbBtn);

        add(bar, BorderLayout.NORTH);
    }

    // ================================================================
    // buildGrid() — creates ROWS x COLS cells with mouse listeners
    // ================================================================
    void buildGrid() {
        grid  = new Node[ROWS][COLS];
        cells = new JPanel[ROWS][COLS];

        JPanel gridPanel = new JPanel(new GridLayout(ROWS, COLS, 1, 1));
        gridPanel.setBackground(new Color(0x1E3A5F)); // grid line color
        gridPanel.setBorder(BorderFactory.createLineBorder(new Color(0x00FF88), 2));

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {

                // Create node (data object)
                Node node = new Node(r, c);
                grid[r][c] = node;

                // Set start and end
                if (r == START_ROW && c == START_COL) { node.isStart = true; startNode = node; }
                if (r == END_ROW   && c == END_COL)   { node.isEnd   = true; endNode   = node; }

                // Create visual cell (JPanel)
                JPanel cell = new JPanel();
                cell.setPreferredSize(new Dimension(CELL_SIZE, CELL_SIZE));
                cells[r][c] = cell;
                refreshCell(r, c); // set initial color

                // Mouse events — using final copies of r and c for lambda
                final int row = r, col = c;
                cell.addMouseListener(new MouseAdapter() {
                    public void mousePressed(MouseEvent e)  { isMousePressed = true; onPress(row, col); }
                    public void mouseEntered(MouseEvent e)  { if (isMousePressed) onDrag(row, col); }
                    public void mouseReleased(MouseEvent e) {
                    isMousePressed = false;
                    isDragStart = false;
                    isDragEnd   = false;
                    }
                });

                gridPanel.add(cell);
            }
        }

        // Wrap in container with padding
        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        wrapper.setBackground(new Color(0x0A192F));
        wrapper.add(gridPanel);
        add(wrapper, BorderLayout.CENTER);
    }

    // ================================================================
    // buildStatusBar() — legend at the bottom
    // ================================================================
    void buildStatusBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 6));
        bar.setBackground(new Color(0x061528));
        bar.setBorder(BorderFactory.createMatteBorder(2, 0, 0, 0, new Color(0x1E3A5F)));

        // Color legend
        bar.add(legend("Start",   C_START));
        bar.add(legend("End",     C_END));
        bar.add(legend("Wall",    new Color(0x374151)));
        bar.add(legend("Weight",  C_WEIGHT));
        bar.add(legend("Visited", C_VISITED));
        bar.add(legend("Path",    C_PATH));

        // Status message
        statusLabel = new JLabel("  Ready — Draw walls, then click Visualize");
        statusLabel.setForeground(new Color(100, 160, 200));
        statusLabel.setFont(new Font("Monospaced", Font.PLAIN, 12));
        bar.add(statusLabel);

        add(bar, BorderLayout.SOUTH);
    }

    // ================================================================
    // MOUSE HANDLERS
    // ================================================================

    // onPress — called when user clicks a cell
    void onPress(int row, int col) {
        if (isRunning) return;        // block clicks during animation
        Node node = grid[row][col];

        if (node.isStart) { isDragStart = true; return; } // begin drag start
        if (node.isEnd)   { isDragEnd   = true; return; } // begin drag end

        // Draw wall or weight
        if (drawMode.equals("weight")) toggleWeight(row, col);
        else                           toggleWall(row, col);
    }

    // onDrag — called when mouse moves over a cell while held down
    void onDrag(int row, int col) {
        if (isRunning) return;
        Node node = grid[row][col];

        // Moving start node
        if (isDragStart && !node.isEnd && !node.isWall) {
            startNode.isStart = false;            // remove from old position
            refreshCell(startNode.row, startNode.col);
            node.isStart = true;                  // place at new position
            startNode    = node;
            refreshCell(row, col);
            return;
        }

        // Moving end node
        if (isDragEnd && !node.isStart && !node.isWall) {
            endNode.isEnd = false;
            refreshCell(endNode.row, endNode.col);
            node.isEnd = true;
            endNode    = node;
            refreshCell(row, col);
            return;
        }

        // Painting wall/weight while dragging
        if (!isDragStart && !isDragEnd) {
            if (drawMode.equals("weight")) toggleWeight(row, col);
            else                           toggleWall(row, col);
        }
    }

    // toggleWall — flip wall on/off
    void toggleWall(int row, int col) {
        Node node = grid[row][col];
        if (node.isStart || node.isEnd) return;
        node.isWall   = !node.isWall;
        node.isWeight = false; // wall removes weight
        node.weight   = 1;
        refreshCell(row, col);
    }

    // toggleWeight — flip weight on/off (costs 5x more to enter)
    void toggleWeight(int row, int col) {
        Node node = grid[row][col];
        if (node.isStart || node.isEnd || node.isWall) return;
        node.isWeight = !node.isWeight;
        node.weight   = node.isWeight ? 5 : 1;
        refreshCell(row, col);
    }

    // ================================================================
    // refreshCell() — repaints one cell based on its node state
    // Called every time a cell's state changes
    // ================================================================
    void refreshCell(int row, int col) {
        Node   node = grid[row][col];
        JPanel cell = cells[row][col];

        if      (node.isStart)  cell.setBackground(C_START);
        else if (node.isEnd)    cell.setBackground(C_END);
        else if (node.isWall)   cell.setBackground(C_WALL);
        else if (node.isWeight) cell.setBackground(C_WEIGHT);
        else                    cell.setBackground(C_EMPTY);

        cell.repaint();
    }

    // ================================================================
    // CLEAR FUNCTIONS
    // ================================================================

    // clearPath — removes animation colors, keeps walls and weights
    void clearPath() {
        stopTimers();
        isRunning = false;
        for (int r = 0; r < ROWS; r++)
            for (int c = 0; c < COLS; c++) {
                grid[r][c].reset(); // reset: isVisited, distance, previousNode, etc.
                refreshCell(r, c);  // repaint to original color
            }
        status("Path cleared — ready");
    }

    // clearBoard — removes everything (walls, weights, animation)
    void clearBoard() {
        stopTimers();
        isRunning = false;
        for (int r = 0; r < ROWS; r++)
            for (int c = 0; c < COLS; c++) {
                Node node = grid[r][c];
                node.isWall   = false;
                node.isWeight = false;
                node.weight   = 1;
                node.reset();
                refreshCell(r, c);
            }
        status("Board cleared");
    }

    // stopTimers — cancels all running animation timers
    void stopTimers() {
        for (javax.swing.Timer t : timers) t.stop();
        timers.clear();
    }

    // ================================================================
    // startVisualization() — picks algorithm and starts animation
    // ================================================================
    void startVisualization() {
        if (isRunning) return;
        clearPath(); // clear old animation first
        isRunning = true;

        // Pick algorithm based on dropdown selection
        int        idx  = algoDropdown.getSelectedIndex();
        String     name;
        List<Node> visited;

        // Call the matching algorithm file
        // Each returns a list of nodes in the ORDER they were visited
        if (idx == 0) {
            name    = "BFS";
            visited = AlgoBFS.run(grid, startNode, endNode);      // calls AlgoBFS.java
        } else if (idx == 1) {
            name    = "DFS";
            visited = AlgoDFS.run(grid, startNode, endNode);      // calls AlgoDFS.java
        } else if (idx == 2) {
            name    = "Dijkstra";
            visited = AlgoDijkstra.run(grid, startNode, endNode); // calls AlgoDijkstra.java
        } else {
            name    = "A*";
            visited = AlgoAStar.run(grid, startNode, endNode);    // calls AlgoAStar.java
        }

        // Build shortest path by tracing back previousNode pointers
        List<Node> path = buildPath();

        // Start animation: show visited first, then shortest path
        animateVisited(visited, path, name);
    }

    // getDelay — returns animation delay in ms based on speed dropdown
    int getDelay() {
        int i = speedDropdown.getSelectedIndex();
        if (i == 0) return 8;   // Fast   (8ms per cell)
        if (i == 1) return 25;  // Medium (25ms per cell)
        return 60;              // Slow   (60ms per cell)
    }

    // ================================================================
    // ANIMATION
    // ================================================================

    // Step 1 — animate visited nodes (blue wave)
    void animateVisited(List<Node> visited, List<Node> path, String name) {
        status("Running " + name + "...");
        int[] i = {0};

        javax.swing.Timer t = new javax.swing.Timer(getDelay(), null);
        t.addActionListener(e -> {
            if (i[0] < visited.size()) {
                Node node = visited.get(i[0]);
                if (!node.isStart && !node.isEnd)
                    cells[node.row][node.col].setBackground(C_VISITED); // color blue
                i[0]++;
            } else {
                t.stop();
                animatePath(path, name, visited.size()); // then show path
            }
        });
        timers.add(t);
        t.start();
    }

    // Step 2 — animate shortest path (gold)
    void animatePath(List<Node> path, String name, int visitedCount) {
        if (path.size() <= 1) {
            // Path not found — end was unreachable
            isRunning = false;
            status(name + " — No path found!   Visited: " + visitedCount + " nodes");
            return;
        }

        int[] i = {0};
        javax.swing.Timer t = new javax.swing.Timer(40, null); // 40ms per path cell
        t.addActionListener(e -> {
            if (i[0] < path.size()) {
                Node node = path.get(i[0]);
                if (!node.isStart && !node.isEnd)
                    cells[node.row][node.col].setBackground(C_PATH); // color gold
                i[0]++;
            } else {
                t.stop();
                isRunning = false;
                status(name + "  |  Visited: " + visitedCount
                     + "  |  Path: " + (path.size() - 1) + " steps");
            }
        });
        timers.add(t);
        t.start();
    }

    // ================================================================
    // buildPath() — traces shortest path from end back to start
    // Every algorithm sets node.previousNode when exploring neighbors
    // We walk backwards: end → previousNode → ... → start
    // ================================================================
    List<Node> buildPath() {
        List<Node> path    = new ArrayList<>();
        Node       current = endNode;

        while (current != null) {
            path.add(0, current);         // add to FRONT (so order is start→end)
            current = current.previousNode;
        }
        return path;
    }

    // ================================================================
    // MAZE GENERATOR — Recursive Division
    //
    // Algorithm:
    //   1. Pick a random row or column to place a wall
    //   2. Leave ONE hole in the wall so maze is solvable
    //   3. Recurse on both halves created by the wall
    //   4. Stop when region is too small to divide
    // ================================================================
    void generateMaze() {
        if (isRunning) return;
        clearBoard();

        List<int[]> walls = new ArrayList<>();
        divide(walls, 1, 1, ROWS - 2, COLS - 2); // collect all wall positions

        // Animate walls appearing one by one
        int[] i = {0};
        javax.swing.Timer t = new javax.swing.Timer(8, null);
        t.addActionListener(e -> {
            if (i[0] < walls.size()) {
                int r = walls.get(i[0])[0];
                int c = walls.get(i[0])[1];
                if (!grid[r][c].isStart && !grid[r][c].isEnd) {
                    grid[r][c].isWall = true;
                    cells[r][c].setBackground(C_WALL);
                }
                i[0]++;
            } else {
                t.stop();
                status("Maze ready — click Visualize!");
            }
        });
        timers.add(t);
        t.start();
    }

    // divide — recursive division: draws a wall with a hole, recurses on halves
    void divide(List<int[]> walls, int r1, int c1, int r2, int c2) {
        if (r2 - r1 < 2 || c2 - c1 < 2) return; // too small to divide

        boolean horiz = (r2 - r1) > (c2 - c1); // divide the LONGER side

        if (horiz) {
            // Pick random row for wall, random column for hole
            int wallR = r1 + 1 + (int)(Math.random() * ((r2 - r1 - 1) / 2)) * 2;
            int holeC = c1 + (int)(Math.random() * ((c2 - c1 + 1) / 2)) * 2;
            for (int c = c1; c <= c2; c++)
                if (c != holeC) walls.add(new int[]{wallR, c}); // add wall, skip hole
            divide(walls, r1, c1, wallR - 1, c2); // recurse TOP half
            divide(walls, wallR + 1, c1, r2, c2); // recurse BOTTOM half
        } else {
            // Pick random column for wall, random row for hole
            int wallC = c1 + 1 + (int)(Math.random() * ((c2 - c1 - 1) / 2)) * 2;
            int holeR = r1 + (int)(Math.random() * ((r2 - r1 + 1) / 2)) * 2;
            for (int r = r1; r <= r2; r++)
                if (r != holeR) walls.add(new int[]{r, wallC}); // add wall, skip hole
            divide(walls, r1, c1, r2, wallC - 1); // recurse LEFT half
            divide(walls, r1, wallC + 1, r2, c2); // recurse RIGHT half
        }
    }

    // ================================================================
    // UI HELPER METHODS — small reusable builders
    // ================================================================

    // btn — creates a styled JButton
    JButton btn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(new Color(200, 230, 255));
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // lbl — creates a small text label
    JLabel lbl(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(new Color(130, 180, 220));
        l.setFont(new Font("SansSerif", Font.PLAIN, 12));
        return l;
    }

    // styleBox — styles a JComboBox dropdown
    void styleBox(JComboBox<String> cb) {
        cb.setBackground(new Color(20, 40, 65));
        cb.setForeground(new Color(200, 230, 255));
        cb.setFont(new Font("SansSerif", Font.PLAIN, 12));
        cb.setFocusable(false);
    }

    // sep — creates a thin vertical separator line
    JPanel sep() {
        JPanel p = new JPanel();
        p.setPreferredSize(new Dimension(1, 28));
        p.setBackground(new Color(40, 70, 100));
        return p;
    }

    // legend — creates a color box + label for the bottom legend
    JPanel legend(String text, Color color) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        p.setBackground(new Color(12, 22, 35));
        JPanel swatch = new JPanel();
        swatch.setPreferredSize(new Dimension(14, 14));
        swatch.setBackground(color);
        swatch.setBorder(BorderFactory.createLineBorder(new Color(50, 80, 110), 1));
        JLabel l = new JLabel(text);
        l.setForeground(new Color(120, 170, 210));
        l.setFont(new Font("Monospaced", Font.PLAIN, 11));
        p.add(swatch); p.add(l);
        return p;
    }

    // status — updates the bottom status bar text
    void status(String text) {
        statusLabel.setText("   " + text);
    }

    // ================================================================
    // main() — ENTRY POINT — this runs first when you start the program
    // ================================================================
    public static void main(String[] args) {
        // invokeLater: correct way to start a Swing GUI application
        // Ensures window is created on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            try {
                // Match the OS look and feel (Windows / Mac / Linux)
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Default Swing look is fine if this fails
            }
            new Main(); // create the window — this runs the constructor
        });
    }
}
