package minesweeper.controller;

import minesweeper.db.UserManagerDB;
import minesweeper.gui.MainFrame;

public final class ScreenController {

    private final MainFrame frame;                                  // reference to the main frame

    public ScreenController(MainFrame frame) {
        this.frame = frame;
    }

    public void showScreen(String name) {                           // Method to switch screens
        frame.showScreen(name);
    }

    public void onSignIn(UserManagerDB userManager) {               // Called after successful sign-in
        frame.setCurrentUser(userManager);
        showScreen("MainMenu");
    }
}
