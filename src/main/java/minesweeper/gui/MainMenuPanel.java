
/*
This class is the main menu screen.
  - Displays user profile information, statistics, and leaderboard
  - Has buttons for starting games and logging out
*/

package minesweeper.gui;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import minesweeper.db.InitDatabase;
import minesweeper.db.UserManagerDB;
import minesweeper.controller.MainMenuListener;
import minesweeper.themes.GeneralTheme;
import minesweeper.themes.MainMenuTheme;
import minesweeper.utils.UIConstants;

public class MainMenuPanel extends JPanel implements Screen {

    private final InitDatabase db;                                  // Connection to the database
    private final MainMenuListener listener;
    private UserManagerDB currentUser;                              // Current logged in user

    private JLabel welcomeLabel;                                    // Swing Components
    private JLabel messageLabel;
    private JLabel gamesPlayedValueLabel;
    private JLabel easyWinsValueLabel;
    private JLabel mediumWinsValueLabel;
    private JLabel hardWinsValueLabel;
    private JButton continueButton;
    private JButton newGameButton;
    private JButton signOutButton;
    private JTable leaderboardTable;

    public MainMenuPanel(InitDatabase db, MainMenuListener listener) {
        this.db = db;
        this.listener = listener;
    }

    @Override
    public void initialise() {                                      // Set up all the components
        
        setBackground(UIConstants.BACKGROUND);
        setLayout(new BorderLayout(30, 30));
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JPanel leftPanel = createLeftPanel();                       // Left panel is for the user profiles and buttons
        JPanel rightPanel = createRightPanel();                     // Right panel is for the leaderboard

        add(leftPanel, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);
    }

    private JPanel createLeftPanel() {                              // Method to create the panel for user profile and buttons
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBackground(UIConstants.BACKGROUND);
        leftPanel.setPreferredSize(new Dimension(380, 0));

        JPanel welcomeCard = MainMenuTheme.createCard();            // Panel of the entire left side    
        welcomeCard.setLayout(new BorderLayout(0, 20));
        
        welcomeLabel = new JLabel("Welcome!", SwingConstants.CENTER);
        welcomeLabel.setFont(GeneralTheme.TITLE_FONT.deriveFont(28f));
        welcomeLabel.setForeground(UIConstants.TITLE);
        welcomeCard.add(welcomeLabel, BorderLayout.NORTH);

        JPanel statsPanel = new JPanel(new GridLayout(2, 2, 12, 12));// Stats panels
        statsPanel.setOpaque(false);

        JPanel gamesPlayedPanel = MainMenuTheme.createStatPanel("0", "Games Played");
        JPanel easyWinsPanel = MainMenuTheme.createStatPanel("0", "Easy Wins");
        JPanel mediumWinsPanel = MainMenuTheme.createStatPanel("0", "Medium Wins");
        JPanel hardWinsPanel = MainMenuTheme.createStatPanel("0", "Hard Wins");

        gamesPlayedValueLabel = (JLabel) gamesPlayedPanel.getComponent(0);
        easyWinsValueLabel = (JLabel) easyWinsPanel.getComponent(0);
        mediumWinsValueLabel = (JLabel) mediumWinsPanel.getComponent(0);
        hardWinsValueLabel = (JLabel) hardWinsPanel.getComponent(0);

        statsPanel.add(gamesPlayedPanel);
        statsPanel.add(easyWinsPanel);
        statsPanel.add(mediumWinsPanel);
        statsPanel.add(hardWinsPanel);

        welcomeCard.add(statsPanel, BorderLayout.CENTER);
        leftPanel.add(welcomeCard);
        leftPanel.add(Box.createVerticalStrut(20));

        JPanel actionsCard = MainMenuTheme.createCard();            // Create buttons
        actionsCard.setLayout(new BoxLayout(actionsCard, BoxLayout.Y_AXIS));

        messageLabel = new JLabel(" ", SwingConstants.CENTER);      // Label to notify users about errors
        GeneralTheme.styleMessageLabel(messageLabel);
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        messageLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        listener.setMessageLabel(messageLabel);

        continueButton = new JButton("Continue Last Game");
        newGameButton = new JButton("Start New Game");
        signOutButton = new JButton("Sign Out");

        GeneralTheme.styleButton(continueButton);
        GeneralTheme.styleButton(newGameButton);
        GeneralTheme.styleButton(signOutButton);

        continueButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        newGameButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        signOutButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));

        continueButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        newGameButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        signOutButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        actionsCard.add(messageLabel);
        actionsCard.add(Box.createVerticalStrut(10));
        actionsCard.add(continueButton);
        actionsCard.add(Box.createVerticalStrut(12));
        actionsCard.add(newGameButton);
        actionsCard.add(Box.createVerticalStrut(12));
        actionsCard.add(signOutButton);

        leftPanel.add(actionsCard);
        leftPanel.add(Box.createVerticalGlue());
        
        continueButton.addActionListener(e -> listener.handleContinueGame());
        newGameButton.addActionListener(e -> listener.handleNewGame());
        signOutButton.addActionListener(e -> listener.handleSignOut());

        return leftPanel;
    }

    private JPanel createRightPanel() {                             // Method to create the panel of the leaderboard
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(UIConstants.BACKGROUND);

        JPanel leaderboardCard = MainMenuTheme.createCard();
        leaderboardCard.setLayout(new BorderLayout(0, 15));

        JLabel leaderboardTitle = new JLabel("Leaderboard", SwingConstants.CENTER);
        leaderboardTitle.setFont(GeneralTheme.TITLE_FONT.deriveFont(32f));
        leaderboardTitle.setForeground(UIConstants.TITLE);
        leaderboardCard.add(leaderboardTitle, BorderLayout.NORTH);

        leaderboardTable = new JTable();                            // Leaderboard table
        MainMenuTheme.styleTable(leaderboardTable);
        
        JScrollPane scrollPane = new JScrollPane(leaderboardTable);
        MainMenuTheme.styleScrollPane(scrollPane);
        
        leaderboardCard.add(scrollPane, BorderLayout.CENTER);
        rightPanel.add(leaderboardCard, BorderLayout.CENTER);

        return rightPanel;
    }

   
    private void loadLeaderboard() throws SQLException {            // Loads all users and populates the leaderboard table
        List<UserManagerDB> users = db.getAllUsers();

        users.sort((u1, u2) -> {                                    // Sort all the users by total wins
            int total1 = u1.getWins("easy") + u1.getWins("medium") + u1.getWins("hard");
            int total2 = u2.getWins("easy") + u2.getWins("medium") + u2.getWins("hard");
            return Integer.compare(total2, total1);
        });

        String[] columns = {"Rank", "Username", "Games Played", "Total Wins"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override                                               // Make it so that you cant edit the table
            public boolean isCellEditable(int row, int column) { return false; }
        };

        int rank = 1;
        for (UserManagerDB u : users) {                             // Add all the users in the table
            int totalWins = u.getWins("easy") + u.getWins("medium") + u.getWins("hard");
            Object[] row = {rank, capitalizeUsername(u.getUsername()), u.getGamesPlayed(), totalWins};
            model.addRow(row);
            rank++;
        }

        leaderboardTable.setModel(model);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);

        for (int i = 0; i < leaderboardTable.getColumnCount(); i++) {
            leaderboardTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        leaderboardTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        leaderboardTable.getColumnModel().getColumn(1).setPreferredWidth(220);
        leaderboardTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        leaderboardTable.getColumnModel().getColumn(3).setPreferredWidth(150);
    }

    private String capitalizeUsername(String username) {            // Capitalizes the first letter of the username
        if (username == null || username.isEmpty()) { return username; }
        return username.substring(0, 1).toUpperCase() + username.substring(1);
    }

    @Override
    public void onShow() {                                          // Method runs when the screen is switched to this panel
        messageLabel.setText(" ");                                  // Reset the message label
        
        if (currentUser != null) {                                  // Welcome the user
            String capitalizedName = capitalizeUsername(currentUser.getUsername());
            welcomeLabel.setText("Welcome, " + capitalizedName + "!");
            
            // Update the stat values
            gamesPlayedValueLabel.setText(String.valueOf(currentUser.getGamesPlayed()));
            easyWinsValueLabel.setText(String.valueOf(currentUser.getWins("easy")));
            mediumWinsValueLabel.setText(String.valueOf(currentUser.getWins("medium")));
            hardWinsValueLabel.setText(String.valueOf(currentUser.getWins("hard")));
        }

        try {
            loadLeaderboard();                                      // Load and display leaderboard
        } catch (SQLException e) {
            e.printStackTrace();
            messageLabel.setForeground(UIConstants.ERROR);
            messageLabel.setText("Error loading leaderboard: " + e.getMessage());
        }
    }

    @Override
    public void onHide() {}

    public void setUser(UserManagerDB user) {
        this.currentUser = user;
        listener.setCurrentUser(user);
    }
}