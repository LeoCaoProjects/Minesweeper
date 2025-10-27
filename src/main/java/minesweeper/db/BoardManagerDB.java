
/*
This class handles saving and loading Minesweeper boards to files.
  - Saves the board state, including cell types and flags
  - Loads saved boards, reconstructing cells, mines, and adjacency counts
  - Tracks difficulty and associates boards with a specific username
  
  - This class is identical to the original BoardIO class, but now with a database
*/

package minesweeper.db;

import minesweeper.core.Board;                                      // Similar methods to the original BoardIO class, but with Derby DB
import minesweeper.core.Cell;
import minesweeper.utils.Constants;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BoardManagerDB {
    
    private final Connection conn;                                  // Connection to the database.
    private final int userId;                                       // The users primary key
    
    public BoardManagerDB(Connection conn, int userId) {            // Default constructor for BoardManagerDB
        this.conn = conn;                                           // Esablish a connection to the DB
        this.userId = userId;                                       // The users primary key
    }
    
    public void saveBoard(Board board) throws SQLException {        // Method used to save the current board onto the DB
        
        List<String> minePositions = new ArrayList<>();             // Save the positioning of the mines
        List<String> boardPositions = new ArrayList<>();            // Save the data of the board.

        for (int r = 0; r < board.getRows(); r++) {                 // Go trhough all cells of the board
            for (int c = 0; c < board.getCols(); c++) {
                // collect all the positions of mines, store (row,col) as a single number.
                if (board.getCell(r, c).isMine()) {
                    minePositions.add((r * board.getCols() + c) + "");
                }
                // collect the data of the board
                boardPositions.add(board.getCell(r, c).display() + "");
            }
        }

        // Store all the relevant data regarding the board onto variables
        String minesStr = String.join(",", minePositions);
        String boardStr = String.join(",", boardPositions);
        String difficulty = board.getDifficulty();

        // Save all the relevant data regarding the board onto the database
        try (PreparedStatement update = conn.prepareStatement(      // Try update first (If the board data already existed, overwrite)
                "UPDATE MinesweeperGames SET mines = ?, board = ?, difficulty = ? WHERE user_id = ?")) {

            update.setString(1, minesStr);                          // Overwrite teh previous board data
            update.setString(2, boardStr);
            update.setString(3, difficulty);
            update.setInt(4, userId);

            // Execute the update query and get the number of affected rows
            int rows = update.executeUpdate();

            if (rows == 0) {                                        // If no row was updated, user hasnt saved a game yet
                try (PreparedStatement insert = conn.prepareStatement(
                        "INSERT INTO MinesweeperGames (user_id, mines, board, difficulty) VALUES (?, ?, ?, ?)")) {

                    insert.setInt(1, userId);                       // Create a new record instead of updating
                    insert.setString(2, minesStr);
                    insert.setString(3, boardStr);
                    insert.setString(4, difficulty);
                    insert.executeUpdate();
                }
            }
        }
    }
    
    public Board loadBoard() throws SQLException {                  // This method is used to load users board data from the DB
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT mines, board, difficulty FROM MinesweeperGames WHERE user_id = ?")) {

            ps.setInt(1, userId);                                   // use userId parameter to the query

            try (ResultSet rs = ps.executeQuery()) {                // Execute the query and get the results
                if (!rs.next()) {                                   // If there is no saved game found for this user
                    System.out.println("No saved board found for user ID: " + userId);
                    return null;
                }

                // Getting the stored game data from the database
                String difficulty = rs.getString("difficulty");
                List<String> minePositions = listConverter(rs.getString("mines"));
                List<String> boardPositions = listConverter(rs.getString("board"));

                Board board = new Board(difficulty);                // Create board using the dificaulty
                
                // Check if the saved board size matches the current board size
                if (boardPositions.size() != board.getRows() * board.getCols()) {
                    System.out.println("Saved board size doesn't match current settings. Generating a new board.");
                    return board;                                   // return fresh board
                }

                // place mines onto the board according to the data (convert back to r,c)
                for (String idxStr : minePositions) {
                    try {
                        int idx = Integer.parseInt(idxStr);         // Convert the string to an integer.
                        int rr = idx / board.getCols();             // Get the correct r, c of the cell
                        int cc = idx % board.getCols();

                        board.setCellToMine(rr, cc);                // Set the cell to a mine

                    } catch (NumberFormatException e) {}
                }

                // mark board as generated only if mine mine count loaded from the file matches preset mines data.
                // if the mines are missmatched, leave generated as false so first click will regenerate mines.
                int[] preset = Constants.presetForDifficulty(difficulty);
                board.setGenerated(minePositions.size() >= preset[2]);

                // recompute adjacency numbers
                board.calculateAdjacencies();
                
                int index = 0;                                      // Place all the board data from the file onto the board
            
                for (int r = 0; r < board.getRows(); r++) {         // Go through every cell of the board   
                    for (int c = 0; c < board.getCols(); c++) {

                        // Go trhough each element in the data file
                        String value = boardPositions.get(index ++).trim();
                        Cell cell = board.getCell(r, c);

                        switch (value) {                            // Update the board calles according to the file data
                            case Constants.HIDDEN: cell.setRevealed(false); break;
                            case Constants.FLAG: cell.setFlagged(true); cell.setRevealed(false); break;
                            case Constants.MINE: cell.setRevealed(true); break;
                            default: cell.setRevealed(true); board.revealedCells++; break;
                        }
                    }
                }

                System.out.println("Loaded board for user ID: " + userId);
                
                return board;
            }
        }
    }
    
    private static List<String> listConverter(String s) {           // Method used to convert the file string into a list.
        List<String> output = new ArrayList<>();

        String[] parts = s.split(",", -1);
        for (String p : parts) {
            output.add(p);
        }
        return output;
    }
}
