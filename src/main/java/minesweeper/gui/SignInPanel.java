
/* 
This class is the sign in screen. 
 - Asks users to enter thier username
 - Checks the database to see if the user exists or needs to be created.
 - Allows the user to sign into the game
*/

package minesweeper.gui;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import minesweeper.db.InitDatabase;
import minesweeper.db.UserManagerDB;
import minesweeper.themes.GeneralTheme;
import minesweeper.utils.UIConstants;
import minesweeper.controller.SignInListener;

public class SignInPanel extends JPanel implements Screen {
    
    private final InitDatabase db;                              // Connection to the database
    private final SignInListener listener;
    
    private JTextField usernameField;                           // Swing components.
    private JButton signInButton;   
    private JLabel messageLabel;

    public SignInPanel(InitDatabase db, SignInListener listener) {
        this.db = db;
        this.listener = listener;
    }

    @Override
    public void initialise() {            // Set up all components, only called once when screen added to Mframe
        
        setBackground(UIConstants.BACKGROUND);
        setLayout(new GridBagLayout());                         // More flexible grid layout for components
        GridBagConstraints gbc = new GridBagConstraints();      // Contraints for components using the gbl
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        
        JLabel titleLabel = new JLabel("Welcome to Minesweeper!");
        titleLabel.setFont(GeneralTheme.TITLE_FONT);
        titleLabel.setForeground(UIConstants.TITLE);
        add(titleLabel, gbc);
        gbc.gridy++;

        usernameField = new JTextField(20);                     // Username entry field
        GeneralTheme.styleTextField(usernameField);
        usernameField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { checkUsernameExists(); }
            public void removeUpdate(DocumentEvent e) { checkUsernameExists(); }
            public void changedUpdate(DocumentEvent e) { checkUsernameExists(); }
        });

        // Listner to see if the user is currently in the entry
        usernameField.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override                                           // If inside the entry, clear the entry
            public void focusGained(java.awt.event.FocusEvent e) {
                if (usernameField.getText().equals(GeneralTheme.ENTRY_PLACEHOLDER)) {
                    usernameField.setText("");
                    usernameField.setForeground(Color.BLACK);
                }
            }
            @Override                                           // If outside the entry, and it is blank, put a placeholder.
            public void focusLost(java.awt.event.FocusEvent e) {
                if (usernameField.getText().isEmpty()) {
                    usernameField.setText(GeneralTheme.ENTRY_PLACEHOLDER);
                    usernameField.setForeground(UIConstants.PLACEHOLDER);
                }
            }
        });
        add(usernameField, gbc);
        gbc.gridy++;

        signInButton = new JButton("Sign In");                  // Sign in button
        GeneralTheme.styleButton(signInButton);
        signInButton.addActionListener(e -> handleSignIn());
        add(signInButton, gbc);
        gbc.gridy++;

        messageLabel = new JLabel(" ");                         // Message label
        GeneralTheme.styleMessageLabel(messageLabel);
        add(messageLabel, gbc);

        this.setFocusable(true);                                // Set the focus (curser) on the panel
        this.requestFocusInWindow();                            // Request focus on the panel itself
    }
    
 
    private void checkUsernameExists() {                        // Checks if the entered username already exists in the database
        
        String username = usernameField.getText().trim().toLowerCase();

        if (username.isEmpty() || username.equals(GeneralTheme.ENTRY_PLACEHOLDER.trim().toLowerCase())) {                               
            messageLabel.setText(" ");                          // Remove the text if nothing in entry
            return;
        }

        try {
            if (db.userExists(username)) {                      // Check if the user exists in the database
                messageLabel.setForeground(UIConstants.SUCCESS);
                messageLabel.setText("User already exists — sign in to continue with this user.");
            } else {
                messageLabel.setForeground(UIConstants.INFO);
                messageLabel.setText("New user — this user will be created.");
            }
        } catch (SQLException ex) {                             // If there is an error with the database.
            messageLabel.setForeground(UIConstants.ERROR);
            messageLabel.setText("Database error: " + ex.getMessage());
        }
    }
    
    private void handleSignIn() {                               // This event listener is called when the sign in button pressed
        
        String username = usernameField.getText().trim().toLowerCase();

        if (username.isEmpty() || username.equals(GeneralTheme.ENTRY_PLACEHOLDER.trim().toLowerCase())) {
            messageLabel.setForeground(UIConstants.ERROR);      // Error if the entry is empty
            messageLabel.setText("Please enter a username!");
            return;
        }

        try {
            if (!db.userExists(username)) {                     // Check if the user exists in the database
                db.createUser(username);                        // If they do not exist, create the new user
                messageLabel.setForeground(UIConstants.INFO);
                messageLabel.setText("Created new user: " + username);
            } else {                                            // Otherwise continue with the saved user
                messageLabel.setForeground(UIConstants.SUCCESS);
                messageLabel.setText("Welcome back, " + username + "!");
            }

            // Create the user manager object
            UserManagerDB userManager = new UserManagerDB(username, db);
            
            listener.onSignIn(userManager);                     // Notify the main frame and controller

        } catch (SQLException ex) {
            ex.printStackTrace();
            messageLabel.setForeground(UIConstants.ERROR);
            messageLabel.setText("Database error: " + ex.getMessage());
        }
    }
    
    @Override
    public void onShow() {                                      // Method runs when the screen is switched to this panel
        usernameField.setText("");                              // Reset all the fields and labels
        messageLabel.setText(" ");      
        
        if (usernameField.getText().isEmpty()) {                // Fill in the placeholders.
            usernameField.setText(GeneralTheme.ENTRY_PLACEHOLDER);
            usernameField.setForeground(Color.GRAY);
        }
    }
    
    @Override
    public void onHide() {}
}
