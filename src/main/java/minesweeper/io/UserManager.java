
/*
This class manages a users profile and saved data.
  - Tracks stats like games played and wins each difficulty
  - Loads and saves user statistics and the current board
  - Provides methods for incrementing stats and checking user existence
*/

package minesweeper.io;

import minesweeper.core.Board;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class UserManager {
    
    public String username;                                 // Store the user and thier data file
    public File file;
    
    public int gamesPlayed;                                 // All of the relavant user data
    public Map<String, Integer> winsByDifficulty;
    public Board board;                                     // This is users current active board, loaded from BoardIO
    public BoardIO usersBoard;                              // saved board on the users file.
    

    public UserManager(String username) {
        this.username = username;
        file = new File("users/" + username + ".txt");      // Path to the users file
        
        this.usersBoard = new BoardIO(username);            // Set up users board data manager
        
        this.winsByDifficulty = new HashMap<>();            // Set up a map to store users wins per dificulty
        winsByDifficulty.put("easy", 0);
        winsByDifficulty.put("medium", 0);
        winsByDifficulty.put("hard", 0);
    }

    public void loadUser() {                                // Method used to load all of the users data to the game
        
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {

            // Load the users data
            gamesPlayed = Integer.parseInt(br.readLine().split(":", 2)[1]);
            winsByDifficulty.put("easy", Integer.parseInt(br.readLine().split(":", 2)[1]));
            winsByDifficulty.put("medium", Integer.parseInt(br.readLine().split(":", 2)[1]));
            winsByDifficulty.put("hard", Integer.parseInt(br.readLine().split(":", 2)[1]));
            
            this.board = usersBoard.loadBoard();            // Load the users last left off board
            
        } catch (IOException | NumberFormatException e) {
            System.out.println("Failed to load saved game for user: " + username);
        }
    }
    
    public void saveUser(Board board) {                     // Method used to save all of the users data onto the file
        
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            
            pw.println("gamesPlayed:" + gamesPlayed);       // Save all the data of the user.
            pw.println("easyGamesWon:" + winsByDifficulty.get("easy"));
            pw.println("mediumGamesWon:" + winsByDifficulty.get("medium"));
            pw.println("hardGamesWon:" + winsByDifficulty.get("hard"));
            pw.println();
            
            usersBoard.saveBoard(board, pw);                // Save all of the users board state and data
            
            pw.flush();
            
            System.out.println("Saved game for user: " + username);
            
        } catch (IOException e) {
            System.out.println("Failed to save game for user: " + username);
        }
    }

    // Methods used by other classes.
    public boolean userExists(String username) { return file.exists(); }
    public void incrementGamesPlayed() { gamesPlayed++; }
    public void incrementGamesWon(String difficulty) {
        winsByDifficulty.put(difficulty, winsByDifficulty.getOrDefault(difficulty, 0) + 1);
    }
}
