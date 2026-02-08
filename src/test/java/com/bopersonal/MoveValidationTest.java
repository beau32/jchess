package com.bopersonal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import org.junit.Before;
import org.junit.Test;

/**
 * Test cases for move parsing and validation across different formats.
 * Ensures NetworkedChessGame and NetworkedChessGameGUI handle moves consistently.
 */
public class MoveValidationTest {
    private GameSession session;

    @Before
    public void setUp() {
        session = new GameSession("White", "Black");
    }

    @Test
    public void testMoveParsingFormat() {
        // Standard format: row col row col (1-8, a-h)
        MoveResult result = session.processMove("2 e 4 e", "White");
        assertNotNull("Move should parse successfully", result);
        assertTrue("Move should be valid", result.isSuccess());
    }

    @Test
    public void testWhitePawnAdvanceTwo() {
        MoveResult result = session.processMove("2 e 4 e", "White");
        assertTrue("White pawn e2-e4 should succeed", result.isSuccess());
    }

    @Test
    public void testBlackPawnAdvanceTwo() {
        session.processMove("2 e 4 e", "White");
        MoveResult result = session.processMove("7 e 5 e", "Black");
        assertTrue("Black pawn e7-e5 should succeed", result.isSuccess());
    }

    @Test
    public void testMoveByWrongColor() {
        session.processMove("2 e 4 e", "White");
        MoveResult result = session.processMove("2 d 4 d", "White");
        assertFalse("White cannot move twice in a row", result.isSuccess());
    }

    @Test
    public void testKnightDevelopment() {
        session.processMove("2 e 4 e", "White");
        session.processMove("7 e 5 e", "Black");
        MoveResult result = session.processMove("1 g 3 f", "White");
        assertTrue("Knight g1-f3 should succeed", result.isSuccess());
    }

    @Test
    public void testAllPawnStartingMoves() {
        for (int col = 0; col < 8; col++) {
            char colLetter = (char)('a' + col);
            GameSession testSession = new GameSession("White", "Black");
            String colStr = String.valueOf(colLetter);
            MoveResult result = testSession.processMove("2 " + colStr + " 4 " + colStr, "White");
            assertTrue("Pawn at column " + colLetter + " should advance 2 squares", result.isSuccess());
        }
    }

    @Test
    public void testConsecutiveValidMoves() {
        assertTrue(session.processMove("2 e 4 e", "White").isSuccess());
        assertEquals(1, session.getMoveCount());
        
        assertTrue(session.processMove("7 e 5 e", "Black").isSuccess());
        assertEquals(2, session.getMoveCount());
        
        assertTrue(session.processMove("1 g 3 f", "White").isSuccess());
        assertEquals(3, session.getMoveCount());
    }
}
