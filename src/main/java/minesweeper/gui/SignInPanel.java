
package minesweeper.gui;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;


import minesweeper.db.InitDatabase;
import minesweeper.db.UserManagerDB;
import minesweeper.controller.ScreenController;

public class SignInPanel extends JPanel implements Screen {
    
    private final InitDatabase db;                              // Connection to the database
    private final ScreenController controller;                  // Class which switches screens
    
    private JTextField usernameField;                           // Swing components.
    private JButton signInButton;   
    private JLabel messageLabel;

    public SignInPanel(InitDatabase db, ScreenController controller) {
        this.db = db;
        this.controller = controller;
    }

    @Override
    public void initialise() {                                  // Set up all components, only called once when screen added to Mframe
        
        setLayout(new GridBagLayout());                         // More flexible grid layout for components
        GridBagConstraints gbc = new GridBagConstraints();      // Contraints for components using the gbl
        gbc.insets = new Insets(10, 10, 10, 10);                // Spacing around components.
        gbc.gridx = 0;
        gbc.gridy = 0;

        add(new JLabel("Welcome to Minesweeper!"), gbc);        // Title page layout ---

        gbc.gridy++;
        add(new JLabel("Username:"), gbc);

        gbc.gridy++;
        usernameField = new JTextField(15);
        add(usernameField, gbc);

        gbc.gridy++;                                            // Sign in button
        signInButton = new JButton("Sign In");  
        add(signInButton, gbc);

        gbc.gridy++;                                            // Message label for error or status messages.
        messageLabel = new JLabel(" ");                         // Initialy set blank
        messageLabel.setForeground(Color.RED);
        add(messageLabel, gbc);
        
        
        signInButton.addActionListener(e -> handleSignIn());    // Add a listener to the sign in button;
        
        // Listener for whenever the text inside the field gets edited.
        usernameField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { checkUsernameExists(); }
            public void removeUpdate(DocumentEvent e) { checkUsernameExists(); }
            public void changedUpdate(DocumentEvent e) { checkUsernameExists(); }
        });
    }
    
    
    private void checkUsernameExists() {                        // Checks if the entered username already exists in the database
        
        String username = usernameField.getText().trim().toLowerCase();

        if (username.isEmpty()) {                               // Remove the text if nothing in entry
            messageLabel.setText(" ");
            return;
        }

        try {
            if (db.userExists(username)) {                      // Check if the user exists in the database
                messageLabel.setForeground(new Color(0, 128, 0));
                messageLabel.setText("User already exists — sign in to continue.");
            } else {
                messageLabel.setForeground(Color.GRAY);
                messageLabel.setText("New user — this name will be created.");
            }
        } catch (SQLException ex) {                             // If there is an error with the database.
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("Database error: " + ex.getMessage());
        }
    }
    
    private void handleSignIn() {                               // This event listener is called when the sign in button pressed
        
        String username = usernameField.getText().trim().toLowerCase();

        if (username.isEmpty()) {                               // Error if the entry is empty
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("Please enter a username!");
            return;
        }

        try {
            if (!db.userExists(username)) {                     // Check if the user exists in the database
                db.createUser(username);                        // If they do not exist, create the new user
                messageLabel.setForeground(Color.GRAY);
                messageLabel.setText("Created new user: " + username);
            } else {                                            // Otherwise continue with the saved user
                messageLabel.setForeground(new Color(0, 128, 0));
                messageLabel.setText("Welcome back, " + username + "!");
            }

            // Create the user manager object
            UserManagerDB userManager = new UserManagerDB(username, db);
            
            controller.onSignIn(userManager);                   // Notify the main frame and controller

        } catch (SQLException ex) {
            ex.printStackTrace();
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("Database error: " + ex.getMessage());
        }
    }
    
    @Override
    public void onShow() {
        usernameField.setText("");
        messageLabel.setText(" ");
    }
    
    @Override
    public void onHide() {}
}
