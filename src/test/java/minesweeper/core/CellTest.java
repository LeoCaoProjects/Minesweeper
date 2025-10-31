/*
 * JUnit test cases for the Cell classes (EmptyCell and MineCell) in Minesweeper.
 * Tests cell states, revealing, flagging, and mine detection.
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
public class CellTest {
    
    private EmptyCell emptyCell;
    private MineCell mineCell;
    
    public CellTest() {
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
        emptyCell = null;
        mineCell = null;
    }

    @Test
    public void testEmptyCellIsNotMine() {                  // Test case 1: EmptyCell should not be a mine
        emptyCell = new EmptyCell(0, 0);
        
        boolean actual = emptyCell.isMine();
        boolean expected = false;
        
        assertEquals(expected, actual);
    }
    
    @Test
    public void testMineCellIsMine() {                      // Test case 2: MineCell should be a mine
        mineCell = new MineCell(0, 0);
        
        boolean actual = mineCell.isMine();
        boolean expected = true;
        
        assertEquals(expected, actual);
    }
    
    @Test
    public void testEmptyCellInitialAdjacentMines() {       // Test case 3: EmptyCell should start with 0 adjacent mines
        emptyCell = new EmptyCell(0, 0);
        
        int actual = emptyCell.getAdjacentMines();
        int expected = 0;
        
        assertEquals(expected, actual);
    }
    
    @Test
    public void testSetAdjacentMinesOnEmptyCell() {         // Test case 4: Set adjacent mines on EmptyCell
        emptyCell = new EmptyCell(0, 0);
        
        emptyCell.setAdjacentMines(3);
        int actual = emptyCell.getAdjacentMines();
        int expected = 3;
        
        assertEquals(expected, actual);
    }
    
    @Test
    public void testCellInitiallyNotRevealed() {            // Test case 5: Cell should not be revealed initially
        emptyCell = new EmptyCell(0, 0);
        
        boolean actual = emptyCell.isRevealed();
        boolean expected = false;
        
        assertEquals(expected, actual);
    }
    
    @Test
    public void testRevealUnflaggedCell() {                 // Test case 6: Reveal an unflagged cell
        emptyCell = new EmptyCell(0, 0);
        
        emptyCell.reveal();
        boolean actual = emptyCell.isRevealed();
        boolean expected = true;
        
        assertEquals(expected, actual);
    }
    
    @Test
    public void testCannotRevealFlaggedCell() {             // Test case 7: Flagged cell should not be revealed
        emptyCell = new EmptyCell(0, 0);
        
        emptyCell.toggleFlag();
        emptyCell.reveal();
        
        boolean actual = emptyCell.isRevealed();
        boolean expected = false;
        
        assertEquals(expected, actual);
    }
    
    @Test
    public void testCellInitiallyNotFlagged() {             // Test case 8: Cell should not be flagged initially
        emptyCell = new EmptyCell(0, 0);
        
        boolean actual = emptyCell.isFlagged();
        boolean expected = false;
        
        assertEquals(expected, actual);
    }
    
    @Test
    public void testToggleFlagOnUnrevealedCell() {          // Test case 9: Toggle flag on unrevealed cell
        emptyCell = new EmptyCell(0, 0);
        
        emptyCell.toggleFlag();
        boolean actualAfterFirstToggle = emptyCell.isFlagged();
        
        emptyCell.toggleFlag();
        boolean actualAfterSecondToggle = emptyCell.isFlagged();
        
        assertTrue(actualAfterFirstToggle);
        assertFalse(actualAfterSecondToggle);
    }
    
    @Test
    public void testCannotFlagRevealedCell() {              // Test case 10: Revealed cell should not be flagged
        emptyCell = new EmptyCell(0, 0);
        
        emptyCell.reveal();
        emptyCell.toggleFlag();
        
        boolean actual = emptyCell.isFlagged();
        boolean expected = false;
        
        assertEquals(expected, actual);
    }
    
    @Test
    public void testGetRowAndColumn() {                     // Test case 11: Get correct row and column values
        emptyCell = new EmptyCell(5, 7);
        
        int actualRow = emptyCell.getRow();
        int actualCol = emptyCell.getCol();
        
        int expectedRow = 5;
        int expectedCol = 7;
        
        assertEquals(expectedRow, actualRow);
        assertEquals(expectedCol, actualCol);
    }
}