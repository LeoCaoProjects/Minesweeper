
package minesweeper.controller;

import javax.swing.JDialog;
import javax.swing.JLabel;

import minesweeper.core.Board;
import minesweeper.db.UserManagerDB;
import minesweeper.gui.MainFrame;
import minesweeper.themes.MainMenuTheme;
import minesweeper.utils.UIConstants;

public class MainMenuListener {                                         // This class is listeners for main menu components

    private final MainFrame frame;
    private UserManagerDB currentUser;
    private JLabel messageLabel;

    public MainMenuListener(MainFrame frame) {
        this.frame = frame;
    }

    public void setMessageLabel(JLabel messageLabel) { this.messageLabel = messageLabel; }
    public void setCurrentUser(UserManagerDB user) { this.currentUser = user; }

    public void handleContinueGame() {                                  // When the user clicks continue previous game button
        Board savedBoard = currentUser.getBoard();                      // Load the users previous board

        if (savedBoard == null || savedBoard.getRevealedCells() == 0) {
            messageLabel.setForeground(UIConstants.ERROR);              // Display error if they dont have a saved game
            messageLabel.setText("No saved game found. Please start a new game!");
        } else {
            messageLabel.setText(" ");
            // Start the game here
            // Switch to the game panel
        }
    }

    public void handleNewGame() {                                       // When the user creates a new game
        messageLabel.setText(" ");
        // Display a pop up that asks the user to choose a dificulty
        JDialog difficultyDialog = MainMenuTheme.createDifficultyDialog(frame, this);
        difficultyDialog.setVisible(true);
    }
    
    public void handleDifficultySelected(JDialog difficultyDialog, String difficulty) {
        difficultyDialog.dispose();                                     // close the popup

        // Start a new game with the chosen dificulty
        System.out.println(difficulty.toLowerCase());
        
        // Board board = new Board(difficulty.toLowerCase());
        // show the game panel, which then shows the board panel
    }


    public void handleSignOut() {                                       // When the user clicks the sign out button
        frame.showScreen("SignIn");                                     // Go to the sign in screen
    }
}
