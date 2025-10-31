
/*
This class handles user interactions with the Minesweeper board.
  - Listens for cell reveal and flag actions
  - Checks win and loss conditions after each cell interaction
  - Updates the GUI, refreshing cell displays and showing messages
  - Uses the UserManagerDB to update player statistics and save load boards
*/

package minesweeper.controller;

import java.sql.SQLException;
import minesweeper.core.Board;
import minesweeper.core.Cell;
import minesweeper.db.UserManagerDB;
import minesweeper.gui.GamePanel;
import minesweeper.gui.MainFrame;
import minesweeper.utils.UIConstants;

public class BoardListener {
    
    private final MainFrame frame;
    private GamePanel gamePanel;
    private UserManagerDB currentUser;
    private boolean gameEnded = false;

    public BoardListener(MainFrame frame) {
        this.frame = frame;
    }

    public void setGamePanel(GamePanel gamePanel) { this.gamePanel = gamePanel; }
    public void setCurrentUser(UserManagerDB user) { this.currentUser = user; }

    public void handleCellReveal(int row, int col) {                    // Listener gets called when cell gets revealed
        if (gamePanel == null || gameEnded) return;
        
        Board board = gamePanel.getCurrentBoard();                      // Get the current board

        Cell cell = board.getCell(row, col);                            // Get the cell that has been revealed

        if (cell.isRevealed() || cell.isFlagged()) {                    // Do not reveal if the cell is flagged or already revealed
            return;
        }

        // Reveal the cell
        board.revealCell(row, col);                                     // Reveal the current cell
        gamePanel.refreshBoard();                                       // refresh the board gui

        if (cell.isMine()) {                                            // If the revealed cell was a mine
            handleGameLoss();                                           // The user has lost the game
        } else {
            checkWinCondition(board);                                   // Otherwise check if the user has won the game
        }
    }

    public void handleCellFlag(int row, int col) {                      // This listener method is called when a cell is flagged
        if (gamePanel == null || gameEnded) return;
        
        Board board = gamePanel.getCurrentBoard();                      // Get the current board
        Cell cell = board.getCell(row, col);                            // Get the cell that has been flagged
        
        if (cell == null || cell.isRevealed()) return;                  // If the cell is already returned, do nothing

        board.toggleFlag(row, col);                                     // Toggle the flag of the cell
        gamePanel.refreshBoard();                                       // refresh the board gui
    }
    
    private void checkWinCondition(Board board) {                       // Check if the user has won the game
        int totalCells = board.getRows() * board.getCols();
        int safeCells = totalCells - board.getTotalMines();

        if (board.getRevealedCells() >= safeCells) {                    // If the number of revealed cells is the same as safe cells
            handleGameWin();                                            // The user has won the game
        }
    }

    private void handleGameWin() {                                      // Method gets called when the user wins the game
        gameEnded = true;                                               // End the game
        Board board = gamePanel.getCurrentBoard();                      // Get the current board
            
        currentUser.incrementGamesPlayed();                             // Update the users stats
        currentUser.incrementGamesWon(board.getDifficulty());           // Increase the difficulty wins
        
        try {                                                           // Save an empty board to the user
            Board emptyBoard = new Board(board.getDifficulty());
            currentUser.saveUser(emptyBoard);
        } catch (SQLException e) {}

        // Show win message and button
        gamePanel.showMessage("Congratulations! You won!", UIConstants.SUCCESS);
        gamePanel.showNewGameButton();
    }

    private void handleGameLoss() {                                     // Method gets called when the user loses the game
        gameEnded = true;                                               // End the game
        Board board = gamePanel.getCurrentBoard();                      // Get the current board
        
        
        for (int r = 0; r < board.getRows(); r++) {                     // Reveal all the mines
            for (int c = 0; c < board.getCols(); c++) {
                Cell cell = board.getCell(r, c);
                if (cell.isMine()) {                                    // If the cell is a mine, reveal it 
                    cell.setRevealed(true);
                }
            }
        }
        
        gamePanel.refreshBoard();                                       // Refresh the board gui to show all the revealed miens
        
        currentUser.incrementGamesPlayed();                             // Update the users stas
        
        try {                                                           // Save an empty board to the user
            Board emptyBoard = new Board(board.getDifficulty());
            currentUser.saveUser(emptyBoard);
        } catch (SQLException e) {}

        // Show loss message and button
        gamePanel.showMessage("Game Over! You hit a mine.", UIConstants.ERROR);
        gamePanel.showNewGameButton();
    }

    public void handleNewGameFromPanel() {                              // Listener gets called when the user clicks new game
        if (gamePanel == null) return;
        
        Board currentBoard = gamePanel.getCurrentBoard();               // Get the users current board
        if (currentBoard == null) return;
        
        Board newBoard = new Board(currentBoard.getDifficulty());       // Start new game with same difficulty
        gamePanel.setBoard(newBoard);
        gamePanel.showMessage(" ", UIConstants.INFO);                   // Reset the messages and game state
        gameEnded = false;
    }

    public void handleBackToMenu() {                                    // Listener gets called when user clicks menu button
        // Save current board state before leaving only if game is still in progress
        if (gamePanel != null && gamePanel.getCurrentBoard() != null && !gameEnded) {
            try {
                Board board = gamePanel.getCurrentBoard();
                
                if (board.isGenerated() && !isGameOver(board)) {        // Only save if game is in progress (first click made)
                    currentUser.saveUser(board);
                }
            } catch (SQLException e) {}
        }
        
        gameEnded = false;                                              // Reset game ended flag
        
        frame.showScreen("MainMenu");                                   // Go back to main menu
    }

    public boolean isGameOver(Board board) {                            // Check if the game is over                 
        
        for (int r = 0; r < board.getRows(); r++) {                     // Check if any mine has been revealed
            for (int c = 0; c < board.getCols(); c++) {
                Cell cell = board.getCell(r, c);
                if (cell.isMine() && cell.isRevealed()) {
                    return true;
                }
            }
        }
        
        int totalCells = board.getRows() * board.getCols();             // Check if the game has been won
        int safeCells = totalCells - board.getTotalMines();
        return board.getRevealedCells() >= safeCells;
    }
}