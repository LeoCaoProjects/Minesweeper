package minesweeper.controller;

import minesweeper.db.InitDatabase;
import minesweeper.db.UserManagerDB;
import minesweeper.gui.MainFrame;
import minesweeper.gui.Screen;

import java.util.HashMap;
import java.util.Map;

public final class ScreenController {

    private final MainFrame frame;                                  // reference to the main frame
    private final InitDatabase db;                                  // Database reference
    private final Map<String, Screen> screens = new HashMap<>();    // Holds all registered screens

    public ScreenController(MainFrame frame, InitDatabase db) {
        this.frame = frame;
        this.db = db;

        // Automatically register screens (All new screens get added here)
        registerScreen("SignIn", new minesweeper.gui.SignInPanel(db, this));
        //registerScreen("MainMenu", new minesweeper.gui.MainMenuPanel(db, this));
    }
    
    private void registerScreen(String name, Screen screen) {       // Method is used to set up the screen
        screen.initialise();
        screens.put(name, screen);
        frame.addScreen(name, screen);
    }

    public void showScreen(String name) {                           // Method to switch screens
        frame.showScreen(name);
    }

    public void onSignIn(UserManagerDB userManager) {               // Called after successful sign-in
        frame.setCurrentUser(userManager);
        showScreen("MainMenu");
    }
}
