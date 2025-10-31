
/* 
This class is theming and styling for the Minesweeper main menu screen.
 - Styled card panels, stat panels and JTable components.
 - Difficulty selection dialog
*/

package minesweeper.themes;

import javax.swing.*;
import java.awt.*;
import javax.swing.table.JTableHeader;
import minesweeper.controller.MainMenuListener;
import minesweeper.utils.UIConstants;

public class MainMenuTheme {                     // This class is in charge of the main menu theme
    
    public static JPanel createCard() {                                     // Creates a styled card panel
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.CARD_BORDER, 1, true),
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));
        return card;
    }
    
    public static JPanel createStatPanel(String value, String label) {      // Creates a styled stat panel
        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        panel.setBackground(UIConstants.BACKGROUND);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.BACKGROUND, 2, true),
            BorderFactory.createEmptyBorder(15, 10, 15, 10)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;

        JLabel valueLabel = new JLabel(value, SwingConstants.CENTER);
        valueLabel.setFont(GeneralTheme.TITLE_FONT.deriveFont(Font.BOLD, 28f));
        valueLabel.setForeground(UIConstants.TITLE);

        JLabel textLabel = new JLabel(label, SwingConstants.CENTER);
        textLabel.setFont(GeneralTheme.SUBTITLE_FONT.deriveFont(14f));
        textLabel.setForeground(UIConstants.BUTTON_BG);

        gbc.gridy = 0;
        panel.add(valueLabel, gbc);
        gbc.gridy = 1;
        gbc.insets = new Insets(5, 0, 0, 0);
        panel.add(textLabel, gbc);

        return panel;
    }
    
    public static void styleTable(JTable table) {                           // Style for tables
        
        table.setEnabled(true);                                             // Allows table interaction 
        table.setRowSelectionAllowed(false);                                // Disables row selection highlighting
        table.setFocusable(false);                                          // No keyboard focus
        table.setFillsViewportHeight(true);                                 // Makes backgroupd fill entire scroll panel
        
        table.setRowHeight(45); 
        table.setFont(GeneralTheme.SUBTITLE_FONT.deriveFont(16f));
        table.setBackground(Color.WHITE);
        table.setForeground(UIConstants.TITLE);
        table.setGridColor(UIConstants.TABLE_GRID);
        
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new Dimension(1, 1));                     // Adds 1 pixel spacing between cells

        JTableHeader header = table.getTableHeader();                       // Table header styling
        header.setFont(GeneralTheme.TITLE_FONT.deriveFont(14f));
        header.setBackground(UIConstants.BUTTON_BG);
        header.setForeground(UIConstants.BUTTON_FG);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 50));
        header.setBorder(BorderFactory.createEmptyBorder());                // Removes defualt header border
        header.setReorderingAllowed(false);                                 // Prevents moving columns
    }   
    
    public static void styleScrollPane(JScrollPane scrollPane) {             // Style for scroll panes
        scrollPane.setBorder(BorderFactory.createLineBorder(UIConstants.CARD_BORDER, 1));
        scrollPane.getViewport().setBackground(Color.WHITE);
        
        // Style vertical scrollbar
        JScrollBar verticalBar = scrollPane.getVerticalScrollBar();
        verticalBar.setPreferredSize(new Dimension(12, 0));
        verticalBar.setBackground(UIConstants.SCROLLBAR_TRACK);
        
        // Custom scroll bar
        verticalBar.setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = UIConstants.SCROLLBAR_THUMB;
                this.trackColor = UIConstants.SCROLLBAR_TRACK;
            }
            
            @Override
            protected JButton createDecreaseButton(int orientation) {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                return button;
            }
            
            @Override
            protected JButton createIncreaseButton(int orientation) {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                return button;
            }
        });
    }
    
    public static JDialog createDifficultyDialog(Component parent, MainMenuListener listener) {           
        JDialog difficultyDialog = new JDialog(                             // Creates difficulty selection pop up
                (Frame) SwingUtilities.getWindowAncestor(parent),
                "Select a Game Difficulty",
                true
        );
        difficultyDialog.setLayout(new BorderLayout(20, 20));
        difficultyDialog.setBackground(UIConstants.BACKGROUND);
        
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(UIConstants.BACKGROUND);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        
        // Pass the listener to the buttons
        JButton easyButton = createDifficultyButton(difficultyDialog, "Easy", listener);
        JButton mediumButton = createDifficultyButton(difficultyDialog, "Medium", listener);
        JButton hardButton = createDifficultyButton(difficultyDialog, "Hard", listener);
        
        contentPanel.add(easyButton);
        contentPanel.add(Box.createVerticalStrut(5));
        contentPanel.add(mediumButton);
        contentPanel.add(Box.createVerticalStrut(5));
        contentPanel.add(hardButton);
        
        difficultyDialog.add(contentPanel, BorderLayout.CENTER);
        difficultyDialog.pack();
        difficultyDialog.setSize(300, difficultyDialog.getHeight());
        difficultyDialog.setLocationRelativeTo(parent);
        
        return difficultyDialog;
    }
    
    private static JButton createDifficultyButton(JDialog difficultyDialog, String difficulty, MainMenuListener listener) {
        JButton button = new JButton(difficulty);
        GeneralTheme.styleButton(button);
        button.setMaximumSize(new Dimension(250, 50));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);                   // Center in BoxLayout

        button.addActionListener(e -> listener.handleDifficultySelected(difficultyDialog, difficulty));

        return button;
    }
}
