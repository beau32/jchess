package com.bopersonal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import org.junit.Before;
import org.junit.Test;

/**
 * Test cases for Board - core game logic and piece movement.
 */
public class BoardTest {
    private Board board;

    @Before
    public void setUp() {
        board = new Board();
    }

    @Test
    public void testInitialBoardSetup() {
        // Check white pieces are at correct positions
        Piece whitePawn = board.getPiece(1, 4); // e2
        assertNotNull("White pawn should be at e2", whitePawn);
        assertEquals("White", whitePawn.getColor());
        assertEquals("Pawn", whitePawn.getType());

        // Check black pieces are at correct positions
        Piece blackPawn = board.getPiece(6, 4); // e7
        assertNotNull("Black pawn should be at e7", blackPawn);
        assertEquals("Black", blackPawn.getColor());
        assertEquals("Pawn", blackPawn.getType());

        // Check kings are in place
        Piece whiteKing = board.getPiece(0, 4); // e1
        assertNotNull("White king should be at e1", whiteKing);
        assertEquals("King", whiteKing.getType());

        Piece blackKing = board.getPiece(7, 4); // e8
        assertNotNull("Black king should be at e8", blackKing);
        assertEquals("King", blackKing.getType());
    }

    @Test
    public void testPawnMovement() {
        // White pawn can move forward 2 squares from starting position
        MoveResult result = board.movePiece(1, 4, 3, 4, "White");
        assertTrue("Pawn should move forward 2 squares", result.isSuccess());
        
        // Verify piece moved
        assertNull("Original square should be empty", board.getPiece(1, 4));
        assertNotNull("Piece should be at new position", board.getPiece(3, 4));
    }

    @Test
    public void testPawnOneMoveForward() {
        // White pawn can move forward 1 square
        MoveResult result = board.movePiece(1, 4, 2, 4, "White");
        assertTrue("Pawn should move forward 1 square", result.isSuccess());
        assertNull("Original square should be empty", board.getPiece(1, 4));
        assertNotNull("Piece should be at new position", board.getPiece(2, 4));
    }

    @Test
    public void testPawnCannotMoveBackward() {
        // Setup: move pawn forward first
        board.movePiece(1, 4, 3, 4, "White");
        
        // Try to move backward - should fail
        MoveResult result = board.movePiece(3, 4, 1, 4, "White");
        assertFalse("Pawn cannot move backward", result.isSuccess());
    }

    @Test
    public void testPawnCannotMoveSideways() {
        MoveResult result = board.movePiece(1, 4, 1, 5, "White");
        assertFalse("Pawn cannot move sideways", result.isSuccess());
    }

    @Test
    public void testKnightMovement() {
        // Knight from b1 to c3 (L-shaped move)
        MoveResult result = board.movePiece(0, 1, 2, 2, "White");
        assertTrue("Knight should move from b1 to c3", result.isSuccess());
    }

    @Test
    public void testKnightInvalidMove() {
        // Knight cannot move straight
        MoveResult result = board.movePiece(0, 1, 2, 1, "White");
        assertFalse("Knight cannot move in straight line", result.isSuccess());
    }

    @Test
    public void testNoPieceMovement() {
        // Try to move empty square
        MoveResult result = board.movePiece(4, 4, 5, 4, "White");
        assertFalse("Cannot move empty square", result.isSuccess());
    }

    @Test
    public void testMoveToOwnPiece() {
        // Try to move to a square occupied by own piece
        MoveResult result = board.movePiece(1, 0, 1, 1, "White");
        assertFalse("Cannot move to square occupied by own piece", result.isSuccess());
    }

    @Test
    public void testPawnCapture() {
        // Setup: move white pawn forward
        board.movePiece(1, 4, 3, 4, "White");
        // Move black pawn forward
        board.movePiece(6, 3, 4, 3, "Black");
        
        // White pawn captures black pawn diagonally
        MoveResult result = board.movePiece(3, 4, 4, 3, "White");
        assertTrue("Pawn should capture diagonally", result.isSuccess());
        assertNotNull("Captured piece square should have white pawn", board.getPiece(4, 3));
    }

    @Test
    public void testMoveHistory() {
        board.movePiece(1, 4, 3, 4, "White");
        board.movePiece(6, 4, 4, 4, "Black");
        
        java.util.List<String> history = board.getMoveHistory();
        assertNotNull("Move history should not be null", history);
        assertEquals("Should have 2 moves in history", 2, history.size());
    }

    @Test
    public void testBishopMovement() {
        // Open up bishop path with e4, e5
        board.movePiece(1, 4, 3, 4, "White");
        board.movePiece(6, 4, 4, 4, "Black");
        
        // White bishop from f1 to c4 (diagonal)
        MoveResult result = board.movePiece(0, 5, 3, 2, "White");
        assertTrue("Bishop should move diagonally", result.isSuccess());
    }

    @Test
    public void testBishopCannotMoveStraight() {
        // Bishop cannot move straight
        MoveResult result = board.movePiece(0, 5, 2, 5, "White");
        assertFalse("Bishop cannot move straight", result.isSuccess());
    }
}
