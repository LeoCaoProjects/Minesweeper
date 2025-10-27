package minesweeper.db;

import minesweeper.core.Board;
import minesweeper.io.ConsoleUI;

import java.sql.SQLException;

public class TestLoadBoardDBConsole {

    public static void main(String[] args) {
        try {

            InitDatabase db = new InitDatabase();

            int leoUserId = 1;  

            BoardManagerDB boardDB = new BoardManagerDB(db.getConnection(), leoUserId);

            Board board = boardDB.loadBoard(leoUserId);

            ConsoleUI ui = new ConsoleUI();

            if (board != null) {
                System.out.println("Loaded board for user_id = " + leoUserId);
                ui.printBoard(board);
            } else {
                System.out.println("No saved board found for user_id = " + leoUserId);
            }

            db.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
