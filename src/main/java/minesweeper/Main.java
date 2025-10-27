
package minesweeper;

import java.sql.SQLException;
import minesweeper.io.MainMenu;
import minesweeper.io.ConsoleUI;

import minesweeper.db.InitDatabase;
import minesweeper.db.UserManagerDB;

public class Main {

    public static void main(String[] args) throws SQLException {
        ConsoleUI ui = new ConsoleUI();
        
        ui.printIntro();                                    // Print the game introduction and rules
        
        InitDatabase db = new InitDatabase();               // Initialize the Database
        
        UserManagerDB user = ui.askAndLoadUser(db);         // Ask for username, and load stats if they exist, or create new user

        MainMenu menu = new MainMenu(user);                 // Initiate the main menu with the user
        menu.show();                                        // Launch the main menu

        ui.close();                                         // Close scanner at program exit
    }
}

