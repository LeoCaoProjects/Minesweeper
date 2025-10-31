
/*
    THIS CLASS IS ONLY FOR DEBUGGING!!! resets the entire database data
*/

package minesweeper.db;

import java.sql.*;

public class ResetDatabaseForTesting {

    public static void main(String[] args) {
        try {
            InitDatabase db = new InitDatabase();
            db.dropTables();

            db.createUserTable();
            db.createMinesweeperTable();

            Connection conn = db.getConnection();

            PreparedStatement psUser = conn.prepareStatement(
                    "INSERT INTO Users (username, games_played, easy_games_won, "
                            + "medium_games_won, hard_games_won) VALUES (?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            
            psUser.setString(1, "leo");
            psUser.setInt(2, 25);
            psUser.setInt(3, 5);
            psUser.setInt(4, 2);
            psUser.setInt(5, 2);
            psUser.executeUpdate();

            System.out.println("User added: Leo (ID: 1)");

            PreparedStatement psGame = conn.prepareStatement(
                    "INSERT INTO MinesweeperGames (user_id, mines, "
                            + "board, difficulty) VALUES (?, ?, ?, ?)"
            );
            
            psGame.setInt(1, 1);
            psGame.setString(2, "3,7,14,15,20,33,40,42,49,56");
            psGame.setString(3, ".,.,.,.,.,.,.,.,.,.,.,.,.,.,.,.,.,.,.,.,.,2,2,2,.,.,.,1,1,1"
                    + ", , ,.,.,.,1, , , , ,.,.,.,1, , , , ,.,.,2,1, , , , ,.,.,1, , , , , ");
            psGame.setString(4, "easy");
            psGame.executeUpdate();
            
            System.out.println("Game added for user ID: 1");
            
            db.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
