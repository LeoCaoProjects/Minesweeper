
/*
This class handles the main game loop and logic of Minesweeper.
  - Displaying the current board state
  - Handling user input for moves (reveal or flag)
  - Detecting game over conditions and win conditions
  - Interfacing with BoardIO for saving/loading
  - Updating internal game statistics
*/

package minesweeper;

import minesweeper.core.Cell;
import minesweeper.core.Board;                              // Importing the game board logic
import minesweeper.io.ConsoleUI;                            // Importing CUI logic

public class Game {
    private final int rows, cols, mines;                    // Game configurations ( board size, mine count )
    public Board board;                                     // The game board
    public boolean hitMine = false;                         // Used to let other classes know that the user has lost
    private final ConsoleUI ui = new ConsoleUI();  ;        // Handles user I/O
    
    public Game(Board board) {                              // Defualt constructor for creating new board, and starting game
        this.board = board;
        this.rows = board.getRows();
        this.cols = board.getCols();
        this.mines = board.getTotalMines();
    }

    public void start() {                                   // Main game loop
        
        boolean gameOver = false;

        while (!gameOver) {                                 // Loop until the game is finished
            
            ui.printBoard(board);                           // Display the current board
            String input = ui.promptMove();                 // Ask the user to play a move
 
            if (input.equals("--")) {                       // If the user wants to exit the current playing game
                ui.printMessage("\nExiting to main menu...");
                break;                                      // exit loop. The main menu will save user data.
            }
            
            int row;
            int col = input.charAt(0) - 'a';                // Get the user column input ( 0 - 26 )
            
            // Check if the input ends with a flag "!", and find out where the number ends.
            int rowEnd = input.endsWith("-") ? input.length() - 1 : input.length(); 
            
            try {                                           // Get the user row input ( 0 - 99 )
                row = Integer.parseInt(input.substring(1, rowEnd)) - 1;
            } catch (NumberFormatException e) {             // Print error if the row is not a int
                ui.printMessage("\nInvalid row number. Try again.");
                continue;
            }

            if (!board.inBounds(row, col)) {                // Check if the input is inside the board.
                ui.printMessage("Coordinates out of bounds. Try again.");
                continue;                                   // Ask for a new input if it is not within the board
            }

            Cell cell = board.getCell(row, col);            // Get the selected cell       

            if (input.endsWith("-")) {
                board.toggleFlag(row, col);                 // If the input ends with a '-', toggle the cells flag
            } else {
                
                board.revealCell(row, col);                 // Attempt to reveal the cell
                
                if (cell.isRevealed() && cell.isMine()) {   // Check if the revealed cell is a mine
                    ui.printBoard(board);                   // Display the current board
                    ui.printMessage("\nYou hit a mine. Game over!");
                    gameOver = true;                        // If the mine is hit, the game is over.
                    hitMine = true;
                    continue;
                }
            }

            if (checkWin()) {                               // Check if the player has one after the move.
                ui.printBoard(board);                       // Display the current board
                ui.printMessage("\nCongratulations! You cleared all safe cells!");
                gameOver = true;                            // The game is over if the player won.
            }
        }
        
        // Return to main menu
    }

    public boolean checkWin() {                            // Checks if the player has revealed all safe cells
        // Player wins if all the safe cells are revealed.
        return board.getRevealedCells() == (rows * cols - mines);
    }
}
