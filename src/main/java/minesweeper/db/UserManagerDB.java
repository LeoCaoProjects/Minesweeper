
/*
This class manages a users profile and saved data.
  - Tracks stats like games played and wins each difficulty
  - Loads and saves user statistics and the current board
  - Provides methods for incrementing stats and checking user existence

  - This class is identical to the original UserManager class, but now with a database
*/

package minesweeper.db;

import minesweeper.core.Board;

import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class UserManagerDB {
    
    private final Connection conn;                                  // Connection to the database.
    public String username;
    private int userId;

    public int gamesPlayed;                                         // All of the relavant user data
    public Map<String, Integer> winsByDifficulty;
    public Board board;                                             // This is users current active board, loaded from DB
    private BoardManagerDB boardDB;                                 // Users saved board on the database (if any)
    
    public UserManagerDB(String username, InitDatabase db) throws SQLException {
        this.conn = db.getConnection();
        this.username = username;
        
        this.winsByDifficulty = new HashMap<>();                    // Set up a map to store users wins per dificulty
        winsByDifficulty.put("easy", 0);
        winsByDifficulty.put("medium", 0);
        winsByDifficulty.put("hard", 0);

        userId = getUserId(username);                               // Check if the user exists in the database.

        boardDB = new BoardManagerDB(conn, userId);                 // Set up the users board database.

        loadUser();                                                 // Load all the users data and board
    }
    
    public void loadUser() throws SQLException {                    // Method used to load all of the users data to the game
        String sql = "SELECT games_played, easy_games_won, medium_games_won, hard_games_won FROM Users WHERE user_id = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {    
                if (rs.next()) {                                    // Load the users data
                    gamesPlayed = rs.getInt("games_played"); 
                    winsByDifficulty.put("easy", rs.getInt("easy_games_won"));
                    winsByDifficulty.put("medium", rs.getInt("medium_games_won"));
                    winsByDifficulty.put("hard", rs.getInt("hard_games_won"));
                }
            }
        }

        board = boardDB.loadBoard();                                // Load the users last left off board
    }
    
    public void saveUser(Board board) throws SQLException {         // Method used to save all of the users data onto the DB
        String sql = "UPDATE Users SET games_played = ?, easy_games_won = ?, "
                + "medium_games_won = ?, hard_games_won = ? WHERE user_id = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {   // Save all the data of the user.
            ps.setInt(1, gamesPlayed);
            ps.setInt(2, winsByDifficulty.get("easy"));
            ps.setInt(3, winsByDifficulty.get("medium"));
            ps.setInt(4, winsByDifficulty.get("hard"));
            ps.setInt(5, userId);
            ps.executeUpdate();
        }

        boardDB.saveBoard(board);                                   // Save all of the users board state and data
        this.board = board;                                         // Save the board to user, just in case they go back
    }
    
    
    // Methods used by other classes.
    public void incrementGamesPlayed() { gamesPlayed++; }
    public void incrementGamesWon(String difficulty) {
        winsByDifficulty.put(difficulty, winsByDifficulty.getOrDefault(difficulty, 0) + 1);
    }
    public String getUsername() { return username; };

    private int getUserId(String username) throws SQLException {    // Get the users ID from the database.
        String sql = "SELECT user_id FROM Users WHERE username = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("user_id");
            }
        }   
        return -1;                                                  // Return -1 if the user is not found
    }
    
    public int getGamesPlayed() { return gamesPlayed; }
    public int getWins(String difficulty) { 
        switch (difficulty) {
            case "easy":   return winsByDifficulty.get("easy");
            case "medium": return winsByDifficulty.get("medium");
            case "hard":   return winsByDifficulty.get("hard");
            default:       return -1;
        }
    }
    
    public Board getBoard() { return board; }
    public void setBoard(Board board) { this.board = board; }
}






