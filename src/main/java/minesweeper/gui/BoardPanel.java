
/*
This class is the GUI of the Minesweeper board itself.
  - Displays the minesweeper board
  - Displays all the cells as buttons
  - Handles mouse interactions
*/


package minesweeper.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import minesweeper.core.Board;
import minesweeper.core.Cell;
import minesweeper.controller.BoardListener;
import minesweeper.themes.GeneralTheme;
import minesweeper.utils.UIConstants;

public class BoardPanel extends JPanel {

    private Board board;                                                // Current board being played
    private final BoardListener listener;   
    private int cellSize;                                               // This is the size of each cell

    public BoardPanel(BoardListener listener) {
        this.listener = listener;
    }

    public void setBoard(Board board) {                                 // Set up the logic of the board
        
        this.board = board;

        removeAll();                                                    // Clear any existing components
        
        if (board == null) { return; }
        
        calculateCellSize();                                            // Calculate the size of each cell based on number of cells
        
        // Use a grid layout for the board
        setLayout(new GridLayout(board.getRows(), board.getCols(), 0, 0));
        
        for (int r = 0; r < board.getRows(); r++) {                     // Create buttons for each cell
            for (int c = 0; c < board.getCols(); c++) {
                JButton cellButton = createCellButton(r, c);
                add(cellButton);
            }
        }
        
        repaint();
        revalidate();                                                   // Let swing know removed all and added, to recalculate
    }
    
    private void calculateCellSize() {                                  // Calculate the size of each cell in the board
        if (board == null) return;
        
        int maxBoardWidth = 600;                                        // This is the size of the board (based of panel size)
        int maxBoardHeight = 470;
        
        int maxCellSizeWidth = maxBoardWidth / board.getCols();         // Calculate each cells size based on number of cells
        int maxCellSizeHeight = maxBoardHeight / board.getRows();
        
        cellSize = Math.min(maxCellSizeWidth, maxCellSizeHeight);       // Get the smallest of the two, cells should be a sqaure
    }

    private JButton createCellButton(int row, int col) {                // Create the button for each cell
        
        Cell cell = board.getCell(row, col);                            // Get the current cell on the board
        
        JButton button = new JButton();                                 // Create a new button
        
        Dimension buttonSize = new Dimension(cellSize, cellSize);
        button.setPreferredSize(buttonSize);
        button.setMinimumSize(buttonSize);
        button.setMaximumSize(buttonSize);
        
        // Style of the button
        button.setFocusPainted(false);                                  // remove the blue focus when button is presswed
        button.setBorderPainted(true);                                  // have a border around the buttons
        button.setContentAreaFilled(false);                             // stop filling with defualt grey colour
        button.setOpaque(true);
        button.setBorder(BorderFactory.createLineBorder(UIConstants.CELL_BORDER, 1));
        button.setMargin(new Insets(0, 0, 0, 0));
        
        updateCellButton(button, cell);                                 // Update this buttons icon
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {                    // When mouse is cliked, highlist cell
                if (!cell.isRevealed()) {
                    button.setBackground(UIConstants.CELL_CLICK);
                }
            }
            
            @Override
            public void mouseReleased(MouseEvent e) {                   // When mouse is released, flag or reveal the cell
                if (SwingUtilities.isLeftMouseButton(e)) {              // If left clicked, reveal the cell
                    listener.handleCellReveal(row, col);
                } else if (SwingUtilities.isRightMouseButton(e)) {      // If right clicked, flag this cell
                    listener.handleCellFlag(row, col);
                }
                
                refreshBoard();
            }
        });
        
        return button;
    }
    
    private void updateCellButton(JButton button, Cell cell) {          // Update the visual of the button based on the game state

        if (cell.isRevealed()) {                                        // Button colour based on if it is revealed or not
            button.setBackground(UIConstants.CELL_REVEALED);
        } else {
            button.setBackground(UIConstants.CELL_HIDDEN);
        }
        
        button.setText("");                                             // clear any previous button icons
        button.setIcon(null);
        
        if (cell.isRevealed()) {                                        // If the button cell is revealed, show the icon underneath
            if (cell.isMine()) {                                        // If the cell is a mine, reveal the mine icon
                button.setText("💣");
                button.setFont(new Font("Segoe UI Emoji", Font.PLAIN, (int)(cellSize * 0.5)));
            } else {                                                    // Otherwise show the number or remain empty        
                int adjacentMines = cell.getAdjacentMines();            // Calculate its adjacent mines
                if (adjacentMines > 0) {                                // If there are adjacent mines, display the number of mines
                    button.setText(String.valueOf(adjacentMines));
                    button.setForeground(UIConstants.getNumberColor(adjacentMines));
                    
                    float fontSize = cellSize * 0.5f;
                    button.setFont(GeneralTheme.TITLE_FONT.deriveFont(Font.BOLD, fontSize));
                }
            }
        } else if (cell.isFlagged()) {                                  // If the cell is not revealed, but it is flagged
            button.setText("🚩");                                       // Display the flag
            button.setFont(new Font("Segoe UI Emoji", Font.PLAIN, (int)(cellSize * 0.5)));
        }
    }
    
    public void refreshBoard() {                                        // This method is the refresh the board aftere every update
        if (board == null) return;
        
        Component[] components = getComponents();                       // Get all the components on the panel
        int index = 0;
        
        for (int r = 0; r < board.getRows(); r++) {                     // Go through every cell in the board
            for (int c = 0; c < board.getCols(); c++) {
                if (index < components.length && components[index] instanceof JButton) {
                    JButton button = (JButton) components[index];       // Get the button from the cell
                    Cell cell = board.getCell(r, c);
                    updateCellButton(button, cell);                     // Update the button
                }
                index++;
            }
        }
        
        repaint();
    }
}