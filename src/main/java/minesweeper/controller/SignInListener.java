
/*
This class handles user interactions on the sign-in screen.
  - Listens for the sign in button click
  - Updates the MainMenuPanel with the signed in user information
  - Switches to the main menu screen
*/

package minesweeper.controller;

import minesweeper.db.UserManagerDB;
import minesweeper.gui.MainFrame;
import minesweeper.gui.MainMenuPanel;

public class SignInListener {                                       // This class handles the button function in the sign in page

    private final MainFrame frame;

    public SignInListener(MainFrame frame) {
        this.frame = frame;
    }

    public void onSignIn(UserManagerDB userManager) {               // When the user presses the sign in button
        
        // Get the main menu panel from the main frame
        MainMenuPanel mainMenu = (MainMenuPanel) frame.getScreen("MainMenu");
        mainMenu.setUser(userManager);                              // Update the user to the signed in user

        frame.showScreen("MainMenu");                               // Display the main menu
    }
}
