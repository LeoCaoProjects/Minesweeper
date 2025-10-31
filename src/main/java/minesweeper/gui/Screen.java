
/*
This interface represents a screen.
*/

package minesweeper.gui;

public interface Screen {
    void initialise();                              // Set up UI components
    void onShow();                                  // Notify the screen that it is being displayed
    void onHide();                                  // Called when switching away from this screen.
}
