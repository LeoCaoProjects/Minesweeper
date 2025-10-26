
/*
This class represents a mine cell on the Minesweeper board.
  - Extends the abstract Cell class
  - Always identifies as a mine
  - Displays as hidden, flagged, or a mine when revealed
  - Adjacent mine count is irrelevant for mines
  - Handles flagged and hidden states according to game rules
*/

package minesweeper.core;

import minesweeper.utils.Constants;

public class MineCell extends Cell {                        // Subclass of Cell that represents a mine. 

    public MineCell(int row, int col) {
        super(row, col);                                    // Call the defualt constructor
    }
    
    // Setters and Getters.
    
    @Override
    public boolean isMine() { return true; }                // Returns true becuase cell is a mine
    @Override
    public int getAdjacentMines() { return -1; }            // This is irrelevant for mines
    @Override
    public void setAdjacentMines(int count) { }             // This is irrelevant for mines

    @Override
    public String display() {                               // What the cell displays to the console
        if (flagged) {
            return Constants.FLAG;                          // If flagged, display flag
        }
        if (!revealed) {
            return Constants.HIDDEN;                        // If not revealed, display hidden
        }
        return Constants.MINE;                              // Display the minee if revealed
    }
}
