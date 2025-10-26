
/*
This class stores constants and utility methods for Minesweeper.
  - Symbols for hidden, flagged, mine, and empty cells
  - Preset board configurations based on difficulty
*/

package minesweeper.utils;

public class Constants {
    public static final String HIDDEN = ".";                // hidden cell
    public static final String FLAG = "@";                  // flagged cell
    public static final String MINE = "X";                  // revealed mine
    public static final String EMPTY = " ";                 // revealed empty cell (0 adjacent mines)
    
    /*
    public static final String HIDDEN = "X";                // hidden cell
    public static final String FLAG = "!";                  // flagged cell
    public static final String MINE = "@";                  // revealed mine
    public static final String EMPTY = ".";                 // revealed empty cell (0 adjacent mines)
    */
    
    // preset board stats depending on dificulty; board size, and mine count
    public static int[] presetForDifficulty(String difficulty) {
        switch (difficulty.trim().toLowerCase()) {
            case "easy":   return new int[]{8, 8, 10};
            case "medium": return new int[]{12,12,20};
            case "hard":   return new int[]{16,16,30};
            default:       return null;
        }
    }
}