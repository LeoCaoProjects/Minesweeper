
/*
This class handles saving and loading Minesweeper boards to files.
  - Saves the board state, including cell types and flags
  - Loads saved boards, reconstructing cells, mines, and adjacency counts
  - Tracks difficulty and associates boards with a specific username
  - Provides helper methods for file I/O and list conversion
*/

package minesweeper.io;

import minesweeper.core.Board;
import minesweeper.core.Cell;
import minesweeper.utils.Constants;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class BoardIO {
    
    public Board board;
    public String difficulty;
    public String username;
    public File file;

    public BoardIO(String username) {                       // Default constructor for borad io
        this.username = username;
        file = new File("users/" + username + ".txt");      // Path to the users data file
    }

    public void saveBoard(Board board, PrintWriter pw) {    // Method used to save the current board onto the file

        List<String> minePositions = new ArrayList<>();     // Save the positioning of the mines
        List<String> boardPositions = new ArrayList<>();    // Save the data of the board.
        
        for (int r = 0; r < board.getRows(); r++) {         // Go trhough all cells of the board
            for (int c = 0; c < board.getCols(); c++) {
                // collect all the positions of mines, store (row,col) as a single number.
                if (board.getCell(r, c).isMine()) {
                    minePositions.add((r * board.getCols() + c) + "");
                }
                // collect the data of the board
                boardPositions.add(board.getCell(r, c).display() + "");
            }
        }

        // Save all the relevant data regarding the board onto the users data file
        pw.println("lastDifficulty:" + board.getDifficulty());
        pw.println("mines:" + String.join(",", minePositions));
        pw.println("board:" + String.join(",", boardPositions));
    }

    public Board loadBoard() {                              // This method is used to load users board data from their file

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {

            // skip the next 5 lines of the file (irrelevant data)
            for (int i = 0; i < 5; i++) { br.readLine(); }

            // Read the data for dificulty, mine positions, and board layout.
            difficulty = br.readLine().split(":", 2)[1].trim();
            List<String> minePositions = listConverter(br.readLine().substring("mines:".length()));
            List<String> boardPositions = listConverter(br.readLine().substring("board:".length()));
            
            Board board = new Board(difficulty);            // Create board using the dificaulty
            
            // Check if the saved board size matches the current board size
            if (boardPositions.size() != board.getRows() * board.getCols()) {
                System.out.println("Saved board size doesn't match current settings. Generating a new board.");
                return board;                               // return fresh board
            }

            // place mines onto the board according to the data (convert back to r,c)
            for (String idxStr : minePositions) {
                try {
                    int idx = Integer.parseInt(idxStr);     // Convert the string to an integer.
                    int rr = idx / board.getCols();         // Get the correct r, c of the cell
                    int cc = idx % board.getCols();

                    board.setCellToMine(rr, cc);            // Set the cell to a mine
                    
                } catch (NumberFormatException e) { }
            }

            // mark board as generated only if mine mine count loaded from the file matches preset mines data.
            // if the mines are missmatched, leave generated as false so first click will regenerate mines.
            int[] preset = Constants.presetForDifficulty(difficulty);
            board.setGenerated(minePositions.size() >= preset[2]);

            // recompute adjacency numbers
            board.calculateAdjacencies();
            
            int index = 0;                                  // Place all the board data from the file onto the board
            
            for (int r = 0; r < board.getRows(); r++) {     // Go through every cell of the board   
                for (int c = 0; c < board.getCols(); c++) {
                    
                    // Go trhough each element in the data file
                    String value = boardPositions.get(index ++).trim();
                    Cell cell = board.getCell(r, c);

                    switch (value) {                        // Update the board calles according to the file data
                        case Constants.HIDDEN: cell.setRevealed(false); break;
                        case Constants.FLAG: cell.setFlagged(true); cell.setRevealed(false); break;
                        case Constants.MINE: cell.setRevealed(true); break;
                        default: cell.setRevealed(true); board.revealedCells++; break;
                    }
                }
            }

            // Let the user know that thier data from the previous game has been loaded in.
            System.out.println("Loaded game for user: " + username);
            
            return board;                                   // Pass this board onto the game.

        } catch (IOException | NumberFormatException e) {
            System.out.println("Failed to load saved game for user: " + username); return null;
        }
    }
    
    private static List<String> listConverter(String s) {   // Method used to convert the file string into a list.
        List<String> output = new ArrayList<>();

        String[] parts = s.split(",", -1);
        for (String p : parts) {
            output.add(p);
        }
        return output;
    }
}
