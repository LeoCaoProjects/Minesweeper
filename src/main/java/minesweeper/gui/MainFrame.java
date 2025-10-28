
package minesweeper.gui;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class MainFrame extends JFrame {
    
    private final CardLayout cardLayout;                                // Used to switch between panels
    private final JPanel mainPanel;                                     // Main container that holds all the screens
    private final Map<String, Screen> screens;                          // Stores all the screens
    private String currentScreen = null;                                // This is the current panel on the screen
    
    public MainFrame() {
        
        setTitle("Minesweeper");                                        // Set up the Jframe
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);                                    // Center the window

        cardLayout = new CardLayout();                                  // Set up to handle screen switching
        mainPanel = new JPanel(cardLayout);                             // Create the main container, and assign the card layout
        
        screens = new HashMap<>();                                      // Map of all the screens

        add(mainPanel);                                                 // Add the main container to the Jframe
        setVisible(true);
    }
    
    public void addScreen(String name, Screen screen) {                 // Flexible adding of screens to the Jframe
        screens.put(name, screen);                                      // Add the screen to the colelction
        mainPanel.add((JPanel) screen, name);                           // Add the screen to the card layout panel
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
    
    public String getCurrentScreen() {return currentScreen;}
}

