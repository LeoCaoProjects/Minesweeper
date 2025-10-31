/*
 * JUnit test cases for the Board class in Minesweeper.
 * Tests board creation, mine generation, cell revealing, and flag toggling.
 */
package minesweeper.core;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author leoca
 */
public class BoardTest {
    
    private Board board;
    
    public BoardTest() {
    }
    
    @BeforeClass
    public static void setUpClass() {
    }
    
    @AfterClass
    public static void tearDownClass() {
    }
    
    @Before
    public void setUp() {
    }
    
    @After
    public void tearDown() {
        board = null;
    }

    @Test
    public void testBoardCreationEasyDifficulty() {         // Test case 1: Easy board dimensions and mine count
        board = new Board("easy");
        
        int actualRows = board.getRows();
        int actualCols = board.getCols();
        int actualMines = board.getTotalMines();
        
        int expectedRows = 8;
        int expectedCols = 8;
        int expectedMines = 10;
        
        assertEquals(expectedRows, actualRows);
        assertEquals(expectedCols, actualCols);
        assertEquals(expectedMines, actualMines);
    }
    
    @Test
    public void testBoardCreationMediumDifficulty() {       // Test case 2: Medium board dimensions and mine count
        board = new Board("medium");
        
        int actualRows = board.getRows();
        int actualCols = board.getCols();
        int actualMines = board.getTotalMines();
        
        int expectedRows = 12;
        int expectedCols = 12;
        int expectedMines = 20;
        
        assertEquals(expectedRows, actualRows);
        assertEquals(expectedCols, actualCols);
        assertEquals(expectedMines, actualMines);
    }
    
    @Test
    public void testBoardCreationHardDifficulty() {         // Test case 3: Hard board dimensions and mine count
        board = new Board("hard");
        
        int actualRows = board.getRows();
        int actualCols = board.getCols();
        int actualMines = board.getTotalMines();
        
        int expectedRows = 16;
        int expectedCols = 16;
        int expectedMines = 30;
        
        assertEquals(expectedRows, actualRows);
        assertEquals(expectedCols, actualCols);
        assertEquals(expectedMines, actualMines);
    }
    
    @Test
    public void testMinesNotGeneratedInitially() {          // Test case 4: Mines should not be generated on board creation
        board = new Board("easy");
        
        boolean actual = board.isGenerated();
        boolean expected = false;
        
        assertEquals(expected, actual);
    }
    
    @Test
    public void testFirstClickGeneratesMines() {            // Test case 5: First click should generate mines
        board = new Board("easy");
        
        board.revealCell(4, 4);
        
        boolean actual = board.isGenerated();
        boolean expected = true;
        
        assertEquals(expected, actual);
    }
    
    @Test
    public void testFirstClickAreaIsSafe() {                // Test case 6: First click and neighbors should not be mines
        board = new Board("easy");
        int clickRow = 4;
        int clickCol = 4;
        
        board.revealCell(clickRow, clickCol);
        
        // Check 3x3 area around first click
        for (int r = clickRow - 1; r <= clickRow + 1; r++) {
            for (int c = clickCol - 1; c <= clickCol + 1; c++) {
                if (board.inBounds(r, c)) {
                    Cell cell = board.getCell(r, c);
                    assertFalse("Cell at (" + r + "," + c + ") should not be a mine", cell.isMine());
                }
            }
        }
    }
    
    @Test
    public void testToggleFlagOnUnrevealedCell() {          // Test case 7: Toggle flag on unrevealed cell
        board = new Board("easy");
        Cell cell = board.getCell(0, 0);
        
        board.toggleFlag(0, 0);
        boolean actualAfterFirstToggle = cell.isFlagged();
        
        board.toggleFlag(0, 0);
        boolean actualAfterSecondToggle = cell.isFlagged();
        
        assertTrue(actualAfterFirstToggle);
        assertFalse(actualAfterSecondToggle);
    }
    
    @Test
    public void testCannotRevealFlaggedCell() {             // Test case 8: Flagged cell should not be revealed
        board = new Board("easy");
        
        board.toggleFlag(0, 0);
        board.revealCell(0, 0);
        
        Cell cell = board.getCell(0, 0);
        boolean actual = cell.isRevealed();
        boolean expected = false;
        
        assertEquals(expected, actual);
    }
    
    @Test
    public void testInBoundsValidCoordinates() {            // Test case 9: Valid coordinates should be in bounds
        board = new Board("easy");
        
        boolean actual = board.inBounds(4, 4);
        boolean expected = true;
        
        assertEquals(expected, actual);
    }
    
    @Test
    public void testInBoundsInvalidCoordinates() {          // Test case 10: Invalid coordinates should be out of bounds
        board = new Board("easy");
        
        boolean actual = board.inBounds(-1, 10);
        boolean expected = false;
        
        assertEquals(expected, actual);
    }
    
    @Test
    public void testRevealedCellsCountIncreases() {         // Test case 11: Revealed cells count should increase after reveal
        board = new Board("easy");
        
        int initialCount = board.getRevealedCells();
        board.revealCell(4, 4);
        int actualCount = board.getRevealedCells();
        
        assertTrue("Revealed cells should increase", actualCount > initialCount);
    }
}