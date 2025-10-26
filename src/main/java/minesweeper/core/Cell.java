
package minesweeper.core;

// Abstract Cell class, make it so that we cannot create a plain cell
// But instead must use subclasses, and extend this class to MineCell and EmptyCell
public abstract class Cell {

    public boolean revealed;                                // True if the player has clicked it.
    public boolean flagged;                                 // True if the player marked it with a flag
    private final int row;                                  // Row of this cell
    private final int col;                                  // Column of this cell

    public Cell(int row, int col) {                         // Defualt constructor: no flags or reveals
        this.row = row;
        this.col = col;
        this.revealed = false;
        this.flagged = false;
    }

    public int getRow() { return row; }
    public int getCol() { return col; }
    
    public void reveal() {                                  // Reveals the cell, but only if not flagged
        if (!flagged) {
            this.revealed = true;
        }
    }
    
    public void toggleFlag() {                              // Toggles the flag
        if (!revealed) {                                    // Can only toggle if cell is not alreadu revealed
            this.flagged = !this.flagged;
        }
    }
    
    // Getters and setters for other classes.
    public boolean isRevealed() { return revealed; }
    public void setRevealed(boolean value) { this.revealed = value; }
    public boolean isFlagged() { return flagged; }
    public void setFlagged(boolean value) { this.flagged = value; }

    // Abstract methods for subclasses to define
    public abstract boolean isMine();                       // Determines if the cell is a mine
    public abstract String display();                       // Display of the cell (hidden, mines, flagged)
    public abstract int getAdjacentMines();                 // Reveals how many mines are nearby
    public abstract void setAdjacentMines(int count);       // Stores how many mines are nearby
}
