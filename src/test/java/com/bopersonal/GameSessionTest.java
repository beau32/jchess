package com.bopersonal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import org.junit.Before;
import org.junit.Test;

/**
 * Test cases for GameSession - the headless game engine providing unified move validation.
 * Ensures both CLI and GUI use consistent move validation logic.
 */
public class GameSessionTest {
    private GameSession session;

    @Before
    public void setUp() {
        session = new GameSession("Alice", "Bob");
    }

    @Test
    public void testInitialState() {
        assertEquals("White", session.getCurrentColor());
        assertEquals(0, session.getMoveCount());
        assertNotNull(session.getBoard());
    }

    @Test
    public void testValidPawnMove() {
        // White pawn from e2 to e4
        MoveResult result = session.processMove("2 e 4 e", "White");
        assertNotNull(result);
        assertTrue("Pawn should move from e2 to e4", result.isSuccess());
        assertEquals("Black", session.getCurrentColor());
        assertEquals(1, session.getMoveCount());
    }

    @Test
    public void testInvalidMoveWrongColor() {
        // Try to move black when it's white's turn
        MoveResult result = session.processMove("7 e 5 e", "Black");
        assertNotNull(result);
        assertFalse("Black cannot move on white's turn", result.isSuccess());
        assertEquals("White", session.getCurrentColor());
        assertEquals(0, session.getMoveCount());
    }

    @Test
    public void testInvalidMoveFormat() {
        // Invalid format - should return a result with isSuccess() = false
        MoveResult result = session.processMove("invalid", "White");
        // GameSession handles invalid format gracefully
        if (result != null) {
            assertFalse("Invalid format should not succeed", result.isSuccess());
        }
    }

    @Test
    public void testTurnToggling() {
        assertEquals("White", session.getCurrentColor());
        
        session.processMove("2 e 4 e", "White");
        assertEquals("Black", session.getCurrentColor());
        
        session.processMove("7 e 5 e", "Black");
        assertEquals("White", session.getCurrentColor());
    }

    @Test
    public void testMoveCountIncrement() {
        assertEquals(0, session.getMoveCount());
        
        session.processMove("2 e 4 e", "White");
        assertEquals(1, session.getMoveCount());
        
        session.processMove("7 e 5 e", "Black");
        assertEquals(2, session.getMoveCount());
    }

    @Test
    public void testPawnCapture() {
        // Setup: e2-e4, e7-e5, d2-d4 (pawn towards center)
        session.processMove("2 e 4 e", "White");
        session.processMove("7 e 5 e", "Black");
        session.processMove("2 d 4 d", "White");
        
        // Black pawn captures white pawn
        MoveResult result = session.processMove("5 e 4 d", "Black");
        assertNotNull(result);
        assertTrue("Black pawn should capture white pawn", result.isSuccess());
        assertEquals("White", session.getCurrentColor());
    }

    @Test
    public void testInvalidPawnMove() {
        // White pawn cannot move 3 squares forward
        MoveResult result = session.processMove("2 e 5 e", "White");
        assertNotNull(result);
        assertFalse("Pawn cannot move 3 squares", result.isSuccess());
    }

    @Test
    public void testKnightMove() {
        // White knight from b1 to c3
        MoveResult result = session.processMove("1 b 3 c", "White");
        assertNotNull(result);
        assertTrue("Knight should move from b1 to c3", result.isSuccess());
        assertEquals("Black", session.getCurrentColor());
    }

    @Test
    public void testBoardPieceRetrieval() {
        Board board = session.getBoard();
        assertNotNull(board);
        
        // White pawns should be at row 2 (index 1)
        Piece pawn = board.getPiece(1, 4); // e2
        assertNotNull("Pawn should exist at e2", pawn);
        assertEquals("White", pawn.getColor());
        assertEquals("Pawn", pawn.getType());
    }

    @Test
    public void testMoveHistoryTracking() {
        session.processMove("2 e 4 e", "White");
        session.processMove("7 e 5 e", "Black");
        
        java.util.List<String> history = session.getBoard().getMoveHistory();
        assertNotNull(history);
        assertEquals(2, history.size());
    }
}
