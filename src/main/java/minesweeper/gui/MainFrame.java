
/*
This class is the main JFrame container for all the screens.
  - Manages all game screens using a CardLayout
  - Allows switching between screens
  - Holds references to all listeners
  - Initializes the embedded database
  - Handles window closing
*/

package minesweeper.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import minesweeper.db.InitDatabase;
import minesweeper.controller.MainMenuListener;
import minesweeper.controller.SignInListener;
import minesweeper.controller.BoardListener;
import minesweeper.core.Board;


public final class MainFrame extends JFrame {
    
    private final CardLayout cardLayout;                                // Used to switch between panels
    private final JPanel mainPanel;                                     // Main container that holds all the screens
    private final Map<String, Screen> screens = new HashMap<>();        // Stores all the screens
    private String currentScreen = null;                                // This is the current panel on the screen
    private final InitDatabase db;                                      // The database that we initialised
    
    private final SignInListener signInListener;                        // All of the component listeners for all screens
    private final MainMenuListener mainMenuListener;
    private final BoardListener boardListener;
    
    public MainFrame() throws SQLException {
        
        setTitle("Minesweeper");                                        // Set up the Jframe
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);           // Handle close manually
        setSize(1100, 700);
        setLocationRelativeTo(null);                                    // Center the window

        cardLayout = new CardLayout();                                  // Set up to handle screen switching
        mainPanel = new JPanel(cardLayout);                             // Create the main container, and assign the card layout
        add(mainPanel);                                                 // Add the main container to the Jframe
        
        db = new InitDatabase();                                        // Initialise the database

        // Set up the screen listeners
        signInListener = new SignInListener(this);
        mainMenuListener = new MainMenuListener(this);
        boardListener = new BoardListener(this);
        
        // Create screens
        SignInPanel signInPanel = new SignInPanel(db, signInListener); 
        MainMenuPanel mainMenuPanel = new MainMenuPanel(db, mainMenuListener);
        GamePanel gamePanel = new GamePanel(boardListener);
        
        boardListener.setGamePanel(gamePanel);                          // Set up reference for BoardListener

        // Add the screens
        addScreen("SignIn", signInPanel);
        addScreen("MainMenu", mainMenuPanel);
        addScreen("Game", gamePanel);
        
        addWindowListener(new WindowAdapter() {                         // Add window listener to save game on close
            @Override
            public void windowClosing(WindowEvent e) {
                handleWindowClose();                                    // Handle the window closing ourselves
            }
        });
        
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
    
    private void handleWindowClose() {                                  // This method makes us handle the window closing
        if ("Game".equals(currentScreen)) {                             // If we are on the game screen, save the current game
            GamePanel gamePanel = (GamePanel) screens.get("Game");
            if (gamePanel != null && gamePanel.getCurrentBoard() != null) {
                Board board = gamePanel.getCurrentBoard();              // Get the current board from the game screen
                
                // Only save if mines have been generated (first click done) and game is not over
                if (board.isGenerated() && !boardListener.isGameOver(board)) {
                    try {
                        gamePanel.getCurrentUser().saveUser(board);
                    } catch (SQLException ex) {}
                } else if (boardListener.isGameOver(board)) {           // If game is over, save an empty board instead
                    try {
                        Board emptyBoard = new Board(board.getDifficulty());
                        gamePanel.getCurrentUser().saveUser(emptyBoard);
                    } catch (SQLException ex) {}
                }
            }
        }
        
        
        try {                                                           // Close database connection
            db.close();
        } catch (SQLException ex) {}
        
        System.exit(0);                                                 // Exit the window
    }
    
    public Screen getScreen(String name) { return screens.get(name); }
}

