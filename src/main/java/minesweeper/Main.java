
package minesweeper;

import minesweeper.io.MainMenu;
import minesweeper.io.ConsoleUI;
import minesweeper.io.UserManager;

public class Main {

    public static void main(String[] args) {
        ConsoleUI ui = new ConsoleUI();
        
        ui.printIntro();                                    // Print the game introduction and rules
        
        UserManager user = ui.askAndLoadUser();             // Ask for username, and load stats if they exist, or create new user

        MainMenu menu = new MainMenu(user);                 // Initiate the main menu with the user
        menu.show();                                        // Launch the main menu

        ui.close();                                         // Close scanner at program exit
    }
}

