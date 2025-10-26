
/*
This class represents an empty cell on the minesweeper board.
  - Extends the abstract Cell class
  - Stores the number of adjacent mines
  - Provides methods to display its state, and get/set adjacent mine counts
  - Handles flagged and hidden states according to game rules
*/

package minesweeper.core;

import minesweeper.utils.Constants;

public class EmptyCell extends Cell {                       // Subclass of Cell that represents a emptycell

    private int adjacentMines;                              // Stores the number of neighboring mines

    public EmptyCell(int row, int col) {
        super(row, col);                                    // Call the defualt constructor
        adjacentMines = 0;                                  // Initialy sets adjacent mines to 0
    }

    // Setters and Getters.
    
    @Override
    public boolean isMine() { return false; }               // Returns false becuase cell is not a mine
    @Override
    public int getAdjacentMines() { return adjacentMines; }
    @Override
    public void setAdjacentMines(int count) { this.adjacentMines = count; }

    
    @Override
    public String display() {                               // What the cell displays to the console
        if (flagged) {
            return Constants.FLAG;                          // If flagged, display flag
        }
        if (!revealed) {
            return Constants.HIDDEN;                        // If not revealed, display hidden
        }
        // If the cell is revelaed, display the number of adjacent mines.
        return (adjacentMines == 0) ? Constants.EMPTY : String.valueOf(adjacentMines);
    }
}
