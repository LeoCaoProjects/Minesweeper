
package minesweeper.db;

import java.sql.*;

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
