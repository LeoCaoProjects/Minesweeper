
package minesweeper.gui;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import minesweeper.db.InitDatabase;
import minesweeper.db.UserManagerDB;
import minesweeper.controller.MainMenuListener;
import minesweeper.controller.SignInListener;


public final class MainFrame extends JFrame {
    
    private final CardLayout cardLayout;                                // Used to switch between panels
    private final JPanel mainPanel;                                     // Main container that holds all the screens
    private final Map<String, Screen> screens = new HashMap<>();        // Stores all the screens
    private String currentScreen = null;                                // This is the current panel on the screen
    private final InitDatabase db;                                      // The database that we initialised
    
    public MainFrame() throws SQLException {
        
        setTitle("Minesweeper");                                        // Set up the Jframe
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);                                    // Center the window

        cardLayout = new CardLayout();                                  // Set up to handle screen switching
        mainPanel = new JPanel(cardLayout);                             // Create the main container, and assign the card layout
        add(mainPanel);                                                 // Add the main container to the Jframe
        
        db = new InitDatabase();                                        // Initialise the database

        // Create listeners
        SignInListener signInListener = new SignInListener(this);
        MainMenuListener mainMenuListener = new MainMenuListener(this);
        
        // Create screens
        SignInPanel signInPanel = new SignInPanel(db, signInListener); 
        MainMenuPanel mainMenuPanel = new MainMenuPanel(db, mainMenuListener);
        
        // Add the screens
        addScreen("SignIn", signInPanel);
        addScreen("MainMenu", mainMenuPanel);
        
        showScreen("SignIn");                                           // Show SignInPanel immediately
        
        setVisible(true);                                               // Displayt he main frame
    }
    
    public void addScreen(String name, Screen screen) {                 // Flexible adding of screens to the Jframe
        screens.put(name, screen);                                      // Add the screen to the colelction
        mainPanel.add((JPanel) screen, name);                           // Add the screen to the card layout panel
        screen.initialise();
    }
    
    public void showScreen(String name) {                               // Method used to switch to the selected screen
        
        if (!screens.containsKey(name)) {                               // Check if the screen exists
            System.err.println("No screen registered with name: " + name);
            return;
        }

        if (currentScreen != null) {                                    // Let the previous screen know that it is being switched
            screens.get(currentScreen).onHide();
        }

        cardLayout.show(mainPanel, name);                               // Show the selected screen using CardLayout
        screens.get(name).onShow();                                     // notify screen it became visible
        currentScreen = name;                                           // Update the current screen
    }
    
    public Screen getScreen(String name) { return screens.get(name); }
}

