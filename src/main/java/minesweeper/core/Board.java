
/*
This class is the minesweeper board logic.
  - Stores cells and tracks revealed/flagged states
  - Generates mines safely on first click
  - Calculates adjacent mine counts
  - Handles revealing cells, toggling flags, and checking bounds
  - Provides setters/getters for board state and saved game loading
*/

package minesweeper.core;

import java.util.Random;
import minesweeper.utils.Constants;

public class Board {

    public String difficulty;                               // This is the boards difficulty
    private final int rows;                                 // Number of rows in the board
    private final int cols;                                 // Number of columns in the board
    private final int totalMines;                           // Total number of mines on the board
    public int revealedCells = 0;                           // Tracks revealed safe cells
    private final Cell[][] grid;                            // 2d grid of cells; mines or empty
    private boolean generated = false;                      // Dont generate mines yet, wait until the first user input

    public Board(String difficulty) {                       // Constructor to create the board with empyty cells.
        
        // This passes the difficutly in order to get the preset data for board size and mine count.
        this.difficulty = difficulty;
        int[] preset = Constants.presetForDifficulty(difficulty);
        
        this.rows = preset[0];                              // Get the preset data according to dificulty.
        this.cols = preset[1];
        this.totalMines = preset[2];
        this.grid = new Cell[rows][cols];                   // Create the 2d board.
        
        initializeBoard();                                  // Fill the board with empyty cells.
    }

    // Getters for other classes to use
    public int getRows() { return rows; }
    public int getCols() { return cols; }
    public int getRevealedCells() { return revealedCells; }
    public int getTotalMines() { return totalMines; }
    public String getDifficulty() { return difficulty; }
    public boolean isGenerated() { return generated; }
    
    
    private void initializeBoard() {                        // Initially create the board with empty cells only
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                grid[r][c] = new EmptyCell(r,c);            // Fill all cells with empty cells.
            }
        }
    }

    private void generateMines(int safeRow, int safeCol) {  // When called, randomly fill in the board with mines
        
        Random random = new Random();
        int placed = 0;                                     // Keep track of the number of mines placed.

        while (placed < totalMines) {                       // Loop untill all the mines have been placed.
            
            int r = random.nextInt(rows);                   // Generate a random row and column,
            int c = random.nextInt(cols);

            if (CheckSafeClick(r, c, safeRow, safeCol)) {   // Check if the cell is the first click or its neighbours.
                continue;                                   // Dont place the mine on the first cicked cell or neighbours.
            }

            if (!(grid[r][c] instanceof MineCell)) {        // Check if the cell already containes a mine
                grid[r][c] = new MineCell(r,c);             // Only place a mine if no mine is here already
                placed++;                                   // Increase the mine count.
            }
        }

        calculateAdjacencies();                             // Update the numbers around the mines
        generated = true;                                   // Set the board as created.
    }

    // This method is to make sure the mine generation doesnt land on the first click or neightboring cells.
    private boolean CheckSafeClick(int mineRow, int mineCol, int safeRow, int safeCol) {
        
        int rowDistance = Math.abs(mineRow - safeRow);      // Calculate the distance from mine to row value
        int colDistance = Math.abs(mineCol - safeCol);      // Calculate the distanculate the distance from me from mine to column value

        return rowDistance <= 1 && colDistance <= 1;        // Return true if the mine is the same as first click or neightbouring
    }

    public void calculateAdjacencies() {                    // For every cell in the board, calculate how many mines are adjacent

        for (int row = 0; row < rows; row++) {              // Go trhough each cell in the board
            for (int col = 0; col < cols; col++) {    
                
                Cell cell = grid[row][col];                 // This is the current cell
                
                if (cell.isMine()) { continue; }            // If the cell is a mine, we skip it, only calculate for empty cells.
                
                int mineCount = 0;                          // Counter for number of mines.

                for (Cell neighbor : getNeighbors(row, col))// Loop through all the neighbours of the current cell.
                {
                    if (neighbor.isMine()) { mineCount++; } // If this neighbour is a mine, increase the mine count.
                }

                cell.setAdjacentMines(mineCount);           // Store the number of adjacent mines to the cell.
            }
        }
    }

    
    private Cell[] getNeighbors(int row, int col) {         // This method returns all the neighbouring cells around a given cell
        
        int[][] offsets = {
            {-1, -1}, {-1, 0}, {-1, 1},
            { 0, -1},          { 0, 1},
            { 1, -1}, { 1, 0}, { 1, 1}};

        // Store all the neightbouring cells into a list.
        java.util.List<Cell> neighbors = new java.util.ArrayList<>();

        for (int[] offset : offsets) {                      // Loop through all neighboring cells; including the diagonals
            int r = row + offset[0];
            int c = col + offset[1];
            
            if (inBounds(r, c)) {                           // Only add the cell if inside the board
                neighbors.add(grid[r][c]);
            }
        }
        
        // Convert the list to an array 
        return neighbors.toArray(new Cell[neighbors.size()]);
    }

    public boolean inBounds(int row, int col) {            // Checks if the cell is inside the board
        boolean rowInBounds = row >= 0 && row < rows;
        boolean colInBounds = col >= 0 && col < cols;

        return rowInBounds && colInBounds;
    }

    public void revealCell(int row, int col) {              // Method to reveal the cell.
        
        Cell cell = grid[row][col];
        
        if (!generated) { generateMines(row, col); }        // Generated mines if its the first click
        
        if (cell.isFlagged()) {                             // Cant reveal if it has been flagged.
            System.out.println("\nThis cell is flagged! Unflag it first.");
            return;
        }
        
        if (cell.isRevealed()) {                            // Cant reveal if it has already been revealed.
            System.out.println("\nThis cell has already been revealed.");
            return;
        }
        
        cell.reveal();                                      // Reveal the cell
        
        if (!cell.isMine()) { revealedCells ++; }           // Increase the revealed cell count if cell is safe.

        if (!cell.isMine() && cell.getAdjacentMines() == 0) // Automatically reveal neighbouring cells if empty.
        {
            for (Cell neighbor : getNeighbors(row, col)) {  // Recursively reveal all the neighbouring cells.
                // Only reveal neighbours that havent already been revealed, and is not flagged.
                if (!neighbor.isRevealed() && !neighbor.isFlagged()) {
                    revealCell(neighbor.getRow(), neighbor.getCol());
                }
            }
        }
    }

    public void toggleFlag(int row, int col) {              // Toggles the flag status of a cell
        if (!inBounds(row, col)) { return; }                // Check if it is in the board
        grid[row][col].toggleFlag();                        // Toggle the flag
    }

    public Cell getCell(int row, int col) {                 // Get the current cell.
        if (!inBounds(row, col)) { return null; }           // Check if it is in the board
        return grid[row][col];                              // Return the cell.
    }
    
    
    /*  
        setters for loading in a previous board
    */
    
    public void setCellToMine(int r, int c) {               // Replace a cell with a mine
        grid[r][c] = new MineCell(r, c);
    }

    public void setCellToEmpty(int r, int c, int count) {   // Set the cell to an empty cell.
        grid[r][c] = new EmptyCell(r, c);                   // Create a empty cell at the inputted cell
        grid[r][c].setAdjacentMines(count);                 // Store the number of adjacent mines.
    }

    public void setCellFlagged(int r, int c, boolean flagged) {
        grid[r][c].setFlagged(flagged);                     // Set the current cell as a flag.
    }

    public void setGenerated(boolean value) {               // Set if the saved board has generated mines or not
        generated = value;
    }
}
