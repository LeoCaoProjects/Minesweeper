
/*
This class is the Main Menu of the Minesweeper game.
  - Displaying user stats
  - Selecting difficulty or continuing the last saved game
  - Starting and restarting games
  - Saving user progress and updating statistics
*/

package minesweeper.io;

import minesweeper.Game;
import minesweeper.core.Board;
import minesweeper.db.UserManagerDB;

import java.sql.SQLException;

public class MainMenu {

    private final ConsoleUI ui;                             // Handles user interaction (input/output in console).
    private final UserManagerDB userManager;                // Manages user data and saves/loads progress.

    public MainMenu(UserManagerDB userManager) {            // Defualt constructor to set up user manager
        this.userManager = userManager;
        this.ui = new ConsoleUI();
    }

    public void show() {                                    // Displays the main menu loop and manages the game flow.
        Board currentBoard = userManager.board;             // Load the users previously saved board (if they have one)
        boolean running = true;                             // For the game loop
        
        while (running) {                                   // Main game loop for main menu
            
            String difficulty;                              // Difficulty of the board.
            
            ui.displayUserStats(userManager);               // Display user stats at the start

            if (currentBoard != null) {                     // Check if the player has already had a previous game

                // Check if they want to continue thier last played game
                if (ui.askContinueLastGame(userManager.username)) {
                                                            // Continue with thier previous board, do nothing.
                } else {                                    // If the user doesnt want to conintue
                    difficulty = ui.selectDifficulty();     // Ask the user to choose a difficulty for the board
                    currentBoard = new Board(difficulty);   // Create a board with chosen difficulty
                }
            } else {                                        // If the user is a new user, and has no previous board
                difficulty = ui.selectDifficulty();         // Ask the user to choose a dificcultye for the new board
                currentBoard = new Board(difficulty);
            }
            
            Game game = new Game(currentBoard);             // Start the game with the generated board, and the user
            game.start();
     
            if (game.checkWin()) {                          // Check if the user has won thier game
                userManager.incrementGamesPlayed();         // If so, update thier games played stats
                userManager.incrementGamesWon(currentBoard.getDifficulty());
                // Create a new board for the user to save
                currentBoard = new Board(currentBoard.getDifficulty());
            }
            try {
                if (game.hitMine == false) {
                    userManager.saveUser(game.board);       // Save the game whenever the user exits mid game
                } else {                                    // If the user hits a mine, create a new board, and update stats
                    userManager.incrementGamesPlayed();
                    currentBoard = new Board(currentBoard.getDifficulty());
                    userManager.saveUser(currentBoard);     // Save the new empty board
                }
            } catch (SQLException e) { 
                System.out.println("Error saving/loading user data: " + e.getMessage());
            }
            
            running = ui.promptReturnToMenu();              // Ask if the user wants to play again or exit
        }

        ui.printMessage("\nThanks for playing, " + userManager.username + "!");
    }
}
