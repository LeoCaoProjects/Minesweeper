
/* 
This class makes a universale theming for the project
 - Consistent fonts for all buttons, and labels
 - Helper methods to style Swing components:
*/

package minesweeper.themes;

import javax.swing.*;
import java.awt.*;
import minesweeper.utils.FontLoader;
import minesweeper.utils.UIConstants;

public class GeneralTheme {                     // This class is in charge of all the component themes

    // Fonts for all of the components
    public static final Font TITLE_FONT = FontLoader.loadFont("/fonts/Fredoka-Regular.ttf", UIConstants.DEFAULT_TITLE_SIZE).deriveFont(Font.BOLD, UIConstants.DEFAULT_TITLE_SIZE);
    public static final Font INPUT_FONT = FontLoader.loadFont("/fonts/Fredoka-Regular.ttf", UIConstants.DEFAULT_INPUT_SIZE);
    public static final Font BUTTON_FONT = FontLoader.loadFont("/fonts/Fredoka-Regular.ttf", UIConstants.DEFAULT_BUTTON_SIZE);
    public static final Font MESSAGE_FONT = FontLoader.loadFont("/fonts/Fredoka-Regular.ttf", UIConstants.DEFAULT_MESSAGE_SIZE);
    public static final Font SUBTITLE_FONT = FontLoader.loadFont("/fonts/Fredoka-Regular.ttf", UIConstants.DEFAULT_MESSAGE_SIZE);
    
    public static final String ENTRY_PLACEHOLDER = "Enter your username";

    public static void styleButton(JButton button) {                        // Style for the buttons
        button.setFont(BUTTON_FONT);
        button.setBackground(UIConstants.BUTTON_BG);
        button.setForeground(UIConstants.BUTTON_FG);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setContentAreaFilled(false);
        button.setOpaque(true);

        button.addMouseListener(new java.awt.event.MouseAdapter() {         // Hover effect for the buttons
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(UIConstants.BUTTON_HOVER);
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(UIConstants.BUTTON_BG);
            }
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                button.setBackground(UIConstants.BUTTON_CLICK);
            }
            @Override
            public void mouseReleased(java.awt.event.MouseEvent e) {        // Set the button release colour based on hover
                if (button.getMousePosition() != null) {
                    button.setBackground(UIConstants.BUTTON_HOVER);
                } else {
                    button.setBackground(UIConstants.BUTTON_BG);
                }
            }
        });
    }

    public static void styleTextField(JTextField field) {                   // Style for text fields
        field.setFont(INPUT_FONT);
        field.setPreferredSize(new Dimension(250, 35));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIConstants.INPUT_BORDER, 2, true),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        field.setText(ENTRY_PLACEHOLDER);
        field.setForeground(UIConstants.PLACEHOLDER);
    }

    public static void styleMessageLabel(JLabel label) {                    // Style for message labels
        label.setFont(MESSAGE_FONT);
        label.setForeground(UIConstants.ERROR);
    }
}
