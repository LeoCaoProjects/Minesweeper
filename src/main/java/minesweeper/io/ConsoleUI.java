
/*
This class handles all console input and output.
  - Displays the game board and user statistics
  - Prompts for moves, difficulty selection, and menu navigation
  - Handles user greetings and loading existing players
  - Provides methods for printing messages and closing the scanner
*/

package minesweeper.io;

import minesweeper.core.Board;
import minesweeper.core.Cell;
import minesweeper.utils.Constants;

import minesweeper.db.InitDatabase;
import minesweeper.db.UserManagerDB;

import java.sql.SQLException;

import java.util.Scanner;

public class ConsoleUI {
    
    public Scanner scanner = new Scanner(System.in);
    
    public void printIntro() {                              // Printing message when the program first runs.
        System.out.println("======= Welcome to Minesweeper ======");
        System.out.println("1. Enter moves in chess notation ('f6' to reveal a tile).");
        System.out.println("2. Add '-' at the end to flag("+ Constants.FLAG +")/unflag a tile ('f6-').");
        System.out.println("3. The first tile you reveal is always safe.");
        System.out.println("4. Goal: Reveal all non mine tiles without detonating a mine("+ Constants.MINE +").\n\n");
    }
    
    /*
    public UserManager askAndLoadUser() {                   // Ask for user to 'sign in'
        
        System.out.print("Enter your username: ");          // Ask for username
        String username = scanner.nextLine().trim();

        UserManager user = new UserManager(username);       // Link the user to the usermanager class to store thier data

        if (user.userExists(username)) {                    // Check if the file / user already exists
            user.loadUser();                                // If they exist, load previous stats and board
            System.out.println("Welcome back, " + username + "!");
        } else {
            System.out.println("Creating new user: " + username);
            System.out.println("Welcome to minesweeper " + username + "!");
        }

        return user;
    }
    */
    
    // New askAndLoadUser class for the database:
    public UserManagerDB askAndLoadUser(InitDatabase db) throws SQLException {
        System.out.print("Enter your username: ");          // Ask for username
        String username = scanner.nextLine().trim();

        if (!db.userExists(username)) {                     // Check if the user exists in DB
            db.createUser(username);                        // Create user if they do not exist
            System.out.println("Created new user: " + username);
            System.out.println("Welcome to Minesweeper " + username + "!");
        } else {
            System.out.println("Welcome back, " + username + "!");
        }

        return new UserManagerDB(username, db);              // Load user stats and board
    }
    
    public void displayUserStats(UserManagerDB userManager) {// Used to display the main menu, and the user stats
        System.out.println("\n\n\n======= Minesweeper Main Menu =======");
        System.out.println("Games Played: " + userManager.gamesPlayed);
        System.out.println("Easy Wins: " + userManager.winsByDifficulty.get("easy"));
        System.out.println("Medium Wins: " + userManager.winsByDifficulty.get("medium"));
        System.out.println("Hard Wins: " + userManager.winsByDifficulty.get("hard"));
        System.out.println("=====================================\n");
    }
    
    public boolean askContinueLastGame(String username) {   // Ask if the user wants to load a previous game
        System.out.print("Would you like to continue your last saved game " + username + "? (y/n): ");
        String input = scanner.nextLine().trim().toLowerCase();
        
        return !input.equals("n");                          // Return the users result.
    }
    
    public String selectDifficulty() {                      // Ask the user to select a dificulty for the game.
        while (true) {
            System.out.print("\nSelect a difficulty Easy (1) Medium (2) Hard (3): ");
            String input = scanner.nextLine().trim();
            
            switch (input) {                                // Return the users selection
                case "1": return "easy";
                case "2": return "medium";
                case "3": return "hard";
                default: System.out.println("\nInvalid choice. Please enter 1, 2, or 3.");
            }
        }
    }
    
    public boolean promptReturnToMenu() {                   // Ask the user if they want to return to the main menu

        System.out.print("\nReturn to main menu? (y/n): "); // Ask if the user wants to play again or exit
        String input = scanner.nextLine().trim().toLowerCase();

        return !input.equals("n");                          // Return the users answer
    }

    public void printBoard(Board board) {                   // Display the current state of the board in the console
        
        int rows = board.getRows();                         // Get the size of the board
        int cols = board.getCols();

        System.out.print("\n\n\n    _");                    // Print top border of the board
        for (int c = 0; c < cols; c++) {
            System.out.print("__");
        }
        System.out.println();

        for (int r = 0; r < rows; r++) {                    // Print each row with its number and cells
            System.out.printf("%2d | ", r + 1);             // Print row number
            
            for (int c = 0; c < cols; c++) {                // Print all the cells of the row.
                Cell cell = board.getCell(r, c);            // Get each cell of the row
                System.out.print(cell.display() + " ");     // Display the cell.
            }
            System.out.println("|");
        }
        
        System.out.print("     ");                          // Print column letters at the bottom
        for (int c = 0; c < cols; c++) {
            System.out.print((char) ('A' + c) + " ");
        }
        System.out.println();
    }

    public String promptMove() {                            // ask the user to enter their next move
        
        String input;

        while (true) {                                      // Loop until the user makes a valid move
            
            // Read the users next move
            System.out.print("\nMake a move ('f6', 'f6!', or '--' to exit): ");
            input = scanner.nextLine().toLowerCase().trim();

            if (input.length() >= 2) { return input; }      // Make sure the move is atleast 2 characters.
            
            // Ask again if input is too short
            System.out.println("\nInvalid input. Try again.");
        }
    }

    public void printMessage(String msg) {                  // Print a message to the user (for game messages or errors)
        System.out.println(msg);
    }

    public void close() {                                   // Close the scanner when the game ends
        scanner.close();
    }
}
