
/*
This class handles the initialisation and basic management of the Minesweeper database.
  - Establishes a connection to an embedded Derby database
  - Creates the tables for users and saved games
  - Methods to check for existing users and create new users
*/


package minesweeper.db;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public final class InitDatabase {

    private Connection conn;
    public final String url = "jdbc:derby:MineDB; create=true";             // Embedded database
    
    public InitDatabase() throws SQLException {
        establishConnection();
        createUserTable();
        createMinesweeperTable();
    }

    public void establishConnection() throws SQLException  {                // Establish a connection to the embedded Derby database
        conn = DriverManager.getConnection(url);
    }
    
    public Connection getConnection() {
        return conn;
    }
    
    public void createUserTable() {                                         // Create the users table
        try (Statement stmt = conn.createStatement()) {
            
            stmt.executeUpdate("""
                CREATE TABLE Users (
                    user_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                    username VARCHAR(50) UNIQUE,
                    games_played INT DEFAULT 0,
                    easy_games_won INT DEFAULT 0,
                    medium_games_won INT DEFAULT 0,
                    hard_games_won INT DEFAULT 0
                )""");    
            
        } catch (SQLException ex) {}
    }

    public void createMinesweeperTable() {                                  // Create the minesweeper table
        try (Statement stmt = conn.createStatement()) {
            
            stmt.executeUpdate("""
                CREATE TABLE MinesweeperGames (     
                    user_id INT PRIMARY KEY,
                    mines VARCHAR(255),
                    board VARCHAR(1000),
                    difficulty VARCHAR(10),
                    FOREIGN KEY (user_id) REFERENCES Users(user_id) 
                )""");

        } catch (SQLException ex) {}
    }
    
    public boolean userExists(String username) throws SQLException {        // Check if the user exists in the Users table
        String sql = "SELECT 1 FROM Users WHERE username = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();                                           // if a row exists, user exists
            }
        }
    }
    
    public void createUser(String username) throws SQLException {           // Creates a new user in the database
        String sql = "INSERT INTO Users (username) VALUES (?)";     
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.executeUpdate();
        }
    }
    
    public List<UserManagerDB> getAllUsers() throws SQLException {          // Returns a list of all the users in the DB
        List<UserManagerDB> users = new ArrayList<>();
        String sql = "SELECT username FROM Users";

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String username = rs.getString("username");
                
                try {                                                       // For each user, create a UserManagerDB instance
                    UserManagerDB user = new UserManagerDB(username, this);
                    users.add(user);
                } catch (SQLException e) {}
            }
        }

        return users;
    }

    public void close() throws SQLException {                               // Method to close the database.
        conn.close();
    }
    
    public void dropTables() throws SQLException {                          // Deleting all the tables (FOR TESTING & DEBUGGING)
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DROP TABLE MinesweeperGames");
            stmt.executeUpdate("DROP TABLE Users");
        }
    }
}
