
/*
This class is the GUI for the Minesweeper game screen.
  - Displays the game board, with other buttons and labels
  - Tracks the current user and their game state
  - Handles board setup and updates
*/

package minesweeper.gui;

import javax.swing.*;
import java.awt.*;

import minesweeper.core.Board;
import minesweeper.controller.BoardListener;
import minesweeper.db.UserManagerDB;
import minesweeper.themes.GeneralTheme;
import minesweeper.utils.UIConstants;

public class GamePanel extends JPanel implements Screen {

    private final BoardListener listener;                               // Component listner class
    private UserManagerDB currentUser;                                  // The current user
    private Board currentBoard;                                         // The current board being played
    
    private JLabel titleLabel;                                          // Swing components
    private JLabel minesRemainingLabel;
    private JLabel messageLabel;
    private JButton backButton;
    private JButton newGameButton;
    private BoardPanel boardPanel;
    private JPanel topPanel;

    public GamePanel(BoardListener listener) {
        this.listener = listener;
    }

    @Override
    public void initialise() {                                          // Initialise all the components
        setBackground(UIConstants.BACKGROUND);
        setLayout(new BorderLayout(20, 20));                            // Use the BorderLayout layout manager
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));     // Add padding around edges of panel

        topPanel = createTopPanel();                                    // Top panel with title and buttons
        topPanel.setPreferredSize(new Dimension(1040, 150));
        topPanel.setMinimumSize(new Dimension(1040, 150));
        topPanel.setMaximumSize(new Dimension(1040, 150));
        add(topPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridBagLayout());           // Create the center panel which holds the baord
        centerPanel.setBackground(UIConstants.BACKGROUND);
        
        boardPanel = new BoardPanel(listener);                          // Create the board panel (the minesweeper game itself)
        
        GridBagConstraints gbc = new GridBagConstraints();              // Set up grid bag layout
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.weighty = 1.0;
        
        centerPanel.add(boardPanel, gbc);                               // Add the board panel into the center panel with layout gbc
        
        add(centerPanel, BorderLayout.CENTER);                          // Then add the center panel to the main screen
    }

    private JPanel createTopPanel() {                                   // Create the top panel with title and buttons
        
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(UIConstants.BACKGROUND);

        JPanel leftPanel = new JPanel();                                // Left panel continas all the the label components
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBackground(UIConstants.BACKGROUND);

        titleLabel = new JLabel("Minesweeper");                         // Title with dificulty
        titleLabel.setFont(GeneralTheme.TITLE_FONT.deriveFont(32f));
        titleLabel.setForeground(UIConstants.TITLE);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        minesRemainingLabel = new JLabel("Mines: 0");                   // Number of remaining mines based on flags placed
        minesRemainingLabel.setFont(GeneralTheme.SUBTITLE_FONT.deriveFont(18f));
        minesRemainingLabel.setForeground(UIConstants.BUTTON_BG);
        minesRemainingLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        messageLabel = new JLabel(" ");                                 // message label for informing the user
        GeneralTheme.styleMessageLabel(messageLabel);
        messageLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        messageLabel.setPreferredSize(new Dimension(400, 25));
        messageLabel.setMinimumSize(new Dimension(400, 25));
        messageLabel.setMaximumSize(new Dimension(400, 25));

        leftPanel.add(titleLabel);                                      // Add all the labels
        leftPanel.add(Box.createVerticalStrut(5));
        leftPanel.add(minesRemainingLabel);
        leftPanel.add(Box.createVerticalStrut(10));
        leftPanel.add(messageLabel);

        JPanel rightPanel = new JPanel();                               // The right side contains all the button components
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBackground(UIConstants.BACKGROUND);
        rightPanel.setPreferredSize(new Dimension(180, 150));
        rightPanel.setMinimumSize(new Dimension(180, 150));
        rightPanel.setMaximumSize(new Dimension(180, 150));

        backButton = new JButton("Back to Menu");                       // Back to main menu button
        GeneralTheme.styleButton(backButton);
        backButton.setPreferredSize(new Dimension(180, 45));
        backButton.setMinimumSize(new Dimension(180, 45));
        backButton.setMaximumSize(new Dimension(180, 45));
        backButton.setAlignmentX(Component.RIGHT_ALIGNMENT);
        backButton.addActionListener(e -> listener.handleBackToMenu());

        newGameButton = new JButton("New Game");                        // New game button
        GeneralTheme.styleButton(newGameButton);
        newGameButton.setPreferredSize(new Dimension(180, 45));
        newGameButton.setMinimumSize(new Dimension(180, 45));
        newGameButton.setMaximumSize(new Dimension(180, 45));
        newGameButton.setAlignmentX(Component.RIGHT_ALIGNMENT);
        newGameButton.setVisible(false);                                // Hide it for now until the game ends
        newGameButton.addActionListener(e -> listener.handleNewGameFromPanel());

        rightPanel.add(backButton);                                     // Add all the buttons
        rightPanel.add(Box.createVerticalStrut(10));
        rightPanel.add(newGameButton);
        rightPanel.add(Box.createVerticalGlue());

        panel.add(leftPanel, BorderLayout.WEST);                        // Add the lef tnad right panels onto the main top panel
        panel.add(rightPanel, BorderLayout.EAST);   

        return panel;
    }

    public void setBoard(Board board) {                                 // Set up the minesweeper board
        this.currentBoard = board;
        boardPanel.setBoard(board);                                     // Create the board in the board panel
        updateMinesRemaining();                                         // Update the mines remaining counter
        hideNewGameButton();                                            // Hide the new game button
        
        String difficulty = board.getDifficulty();                      // Update title with difficulty
        String capitalizedDifficulty = difficulty.substring(0, 1).toUpperCase() + difficulty.substring(1);
        titleLabel.setText("Minesweeper - " + capitalizedDifficulty);
    }

    public void setUser(UserManagerDB user) {
        this.currentUser = user;
        listener.setCurrentUser(user);
    }

    public void updateMinesRemaining() {                                // Update the number of mines remaining label
        if (currentBoard != null) {
            int flaggedCount = 0;   
            
            for (int r = 0; r < currentBoard.getRows(); r++) {          // Count the number of flagged tiles
                for (int c = 0; c < currentBoard.getCols(); c++) {
                    if (currentBoard.getCell(r, c).isFlagged()) {
                        flaggedCount++;
                    }
                }
            }

            int remaining = currentBoard.getTotalMines() - flaggedCount;// Calculate the number of 'remaining' mines
            if (remaining < 0) { remaining = 0; }                       // Dont show negative numbers
            
            minesRemainingLabel.setText("Mines: " + remaining);         // Update the label
        }
    }
    
    public void showNewGameButton() { newGameButton.setVisible(true); }
    public void hideNewGameButton() { newGameButton.setVisible(false); }
    public Board getCurrentBoard() { return currentBoard; }
    public UserManagerDB getCurrentUser() { return currentUser; }

    public void showMessage(String message, Color color) {
        messageLabel.setText(message);
        messageLabel.setForeground(color);
    }
    
    public void refreshBoard() {
        boardPanel.refreshBoard();
        updateMinesRemaining();
    }

    @Override
    public void onShow() {
        messageLabel.setText(" ");
        hideNewGameButton();
        if (currentBoard != null) {
            updateMinesRemaining();
        }
    }

    @Override
    public void onHide() {}
}