package minesweeper;

import minesweeper.gui.MainFrame;
import javax.swing.SwingUtilities;

public class MainGUI {

    public static void main(String[] args) {
        
        Runnable task = new Runnable() {                    // Create a Runnable task that will run the GUI
            
            @Override
            public void run() {
                try {
                    new MainFrame();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };

        SwingUtilities.invokeLater(task);
    }
}
