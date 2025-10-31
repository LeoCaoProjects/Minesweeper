
/* 
Defines all the UI constants for Minesweeper.
 - Universal colours for all components
 - Default font sizes for components
*/

package minesweeper.utils;

import java.awt.*;

public class UIConstants {
    
    //      COLOURS
    public static final Color BACKGROUND = new Color(245, 245, 245);        // Panel backgrounds
    public static final Color ERROR = new Color(220, 50, 50);               // Error messages
    public static final Color SUCCESS = new Color(0, 128, 0);               // Success messages
    public static final Color INFO = new Color(80, 80, 80);                 // Info message

    public static final Color BUTTON_BG = new Color(50, 50, 50);            // Default button
    public static final Color BUTTON_FG = Color.WHITE;                      // Button text
    public static final Color BUTTON_HOVER = new Color(90, 90, 90);         // Hover button
    public static final Color BUTTON_CLICK = new Color(120, 120, 120);      // Clicked button    
    
    public static final Color INPUT_BORDER = new Color(100, 100, 100);      // Textfield border
    public static final Color PLACEHOLDER = Color.GRAY;                     // Placeholder text
    public static final Color TITLE = new Color(0, 0, 0);                   // Default title color
    
    //      Card and table colors
    public static final Color CARD_BORDER = new Color(200, 200, 200);       // Card borders
    public static final Color TABLE_GRID = new Color(230, 230, 230);        // Table grid lines

    //      Scrollbar colors
    public static final Color SCROLLBAR_THUMB = new Color(150, 150, 150);   // Scrollbar thumb
    public static final Color SCROLLBAR_TRACK = new Color(240, 240, 240);   // Scrollbar track
    
    //      Board cell colors
    public static final Color CELL_HIDDEN = new Color(200, 200, 200);       // Unrevealed cell
    public static final Color CELL_REVEALED = new Color(240, 240, 240);     // Revealed safe cell
    public static final Color CELL_CLICK = new Color(180, 180, 180);        // Clicked cell
    public static final Color CELL_BORDER = new Color(160, 160, 160);       // Cell border
    
    //      Number colors for adjacent mines (these are the defualt minesweeper colours)    
    public static Color getNumberColor(int number) {
        switch (number) {
            case 1: return new Color(0, 0, 255);
            case 2: return new Color(0, 128, 0);
            case 3: return new Color(255, 0, 0);
            case 4: return new Color(0, 0, 139);
            case 5: return new Color(139, 0, 0);
            case 6: return new Color(0, 139, 139);
            case 7: return new Color(0, 0, 0);
            case 8: return new Color(128, 128, 128);
            default: return TITLE;
        }
    }

    //      FONT SIZES
    public static final float DEFAULT_TITLE_SIZE = 32f;
    public static final float DEFAULT_INPUT_SIZE = 18f;
    public static final float DEFAULT_BUTTON_SIZE = 18f;
    public static final float DEFAULT_MESSAGE_SIZE = 14f;
}
