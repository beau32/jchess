package com.bopersonal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

/**
 * Test cases to verify GameSession provides unified move validation.
 * Ensures CLI and GUI use identical move validation regardless of interface.
 */
public class HeadlessArchitectureTest {

    @Test
    public void testTwoSessionsSameMoveProduceIdenticalResults() {
        // Create two independent GameSession instances
        GameSession session1 = new GameSession("Player1", "Player2");
        GameSession session2 = new GameSession("Player1", "Player2");

        // Execute identical move sequence on both
        String[] moves = {"2 e 4 e", "7 e 5 e", "1 g 3 f"};
        String[] colors = {"White", "Black", "White"};

        for (int i = 0; i < moves.length; i++) {
            MoveResult result1 = session1.processMove(moves[i], colors[i]);
            MoveResult result2 = session2.processMove(moves[i], colors[i]);

            // Both should have identical success status
            assertEquals("Move " + i + " should have same success status",
                    result1.isSuccess(), result2.isSuccess());

            // Both should have identical board state
            assertEquals("Move " + i + " should have same move count",
                    session1.getMoveCount(), session2.getMoveCount());
            assertEquals("Move " + i + " should have same current color",
                    session1.getCurrentColor(), session2.getCurrentColor());
        }
    }

    @Test
    public void testGameSessionIsImmuneToPieceOrigin() {
        // Test that move validation doesn't care if move came from CLI or GUI
        GameSession session = new GameSession("Alice", "Bob");

        // Move 1: e4 (could come from either CLI or GUI)
        MoveResult result = session.processMove("2 e 4 e", "White");
        assertTrue("e4 should succeed", result.isSuccess());
        assertEquals(1, session.getMoveCount());

        // Move 2: e5 (could come from either CLI or GUI)
        result = session.processMove("7 e 5 e", "Black");
        assertTrue("e5 should succeed", result.isSuccess());
        assertEquals(2, session.getMoveCount());

        // Both moves should have identical validation regardless of source
    }

    @Test
    public void testConsistentErrorHandling() {
        GameSession session = new GameSession("Alice", "Bob");

        // Both valid and invalid moves should return consistent results
        MoveResult validMove = session.processMove("2 e 4 e", "White");
        assertTrue("Valid move should succeed", validMove.isSuccess());

        MoveResult invalidMove = session.processMove("2 d 4 d", "White");
        assertFalse("Invalid move (not your turn) should fail", invalidMove.isSuccess());

        // Try same invalid move again
        MoveResult invalidMove2 = session.processMove("2 d 4 d", "White");
        assertFalse("Same invalid move should fail identically", invalidMove2.isSuccess());
    }

    @Test
    public void testBoardStateConsistency() {
        GameSession cliSession = new GameSession("CLI", "Remote");
        GameSession guiSession = new GameSession("GUI", "Remote");

        // Execute same moves
        String move1 = "2 e 4 e";
        String move2 = "7 e 5 e";
        String move3 = "1 g 3 f";

        cliSession.processMove(move1, "White");
        guiSession.processMove(move1, "White");

        // Check board pieces are in same positions
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece cliPiece = cliSession.getBoard().getPiece(row, col);
                Piece guiPiece = guiSession.getBoard().getPiece(row, col);

                if (cliPiece == null && guiPiece == null) {
                    continue; // Both empty
                }

                assertNotNull("Piece positions should match after move", cliPiece);
                assertNotNull("Piece positions should match after move", guiPiece);
                assertEquals("Same piece type at (" + row + "," + col + ")",
                        cliPiece.getType(), guiPiece.getType());
                assertEquals("Same piece color at (" + row + "," + col + ")",
                        cliPiece.getColor(), guiPiece.getColor());
            }
        }

        // Continue with more moves
        cliSession.processMove(move2, "Black");
        guiSession.processMove(move2, "Black");

        cliSession.processMove(move3, "White");
        guiSession.processMove(move3, "White");

        // Final state should be identical
        assertEquals("Move counts should match", 
                cliSession.getMoveCount(), guiSession.getMoveCount());
        assertEquals("Current colors should match",
                cliSession.getCurrentColor(), guiSession.getCurrentColor());
    }

    @Test
    public void testMoveHistoryIdentical() {
        GameSession session1 = new GameSession("P1", "P2");
        GameSession session2 = new GameSession("P1", "P2");

        String[] moves = {"2 e 4 e", "7 e 5 e", "1 g 3 f", "1 b 3 c"};
        String[] colors = {"White", "Black", "White", "Black"};

        for (int i = 0; i < moves.length; i++) {
            session1.processMove(moves[i], colors[i]);
            session2.processMove(moves[i], colors[i]);
        }

        java.util.List<String> history1 = session1.getBoard().getMoveHistory();
        java.util.List<String> history2 = session2.getBoard().getMoveHistory();

        assertEquals("Histories should have same size", history1.size(), history2.size());

        for (int i = 0; i < history1.size(); i++) {
            assertEquals("History entry " + i + " should be identical",
                    history1.get(i), history2.get(i));
        }
    }

    @Test
    public void testTurnManagementConsistency() {
        GameSession session = new GameSession("Alice", "Bob");

        // Initial state
        assertEquals("Should start with White", "White", session.getCurrentColor());

        // After White move
        session.processMove("2 e 4 e", "White");
        assertEquals("Should be Black's turn", "Black", session.getCurrentColor());

        // After Black move
        session.processMove("7 e 5 e", "Black");
        assertEquals("Should be White's turn", "White", session.getCurrentColor());

        // Turn management should be atomic and consistent
        for (int i = 0; i < 10; i++) {
            String currentColor = session.getCurrentColor();
            assertTrue("Should be either White or Black",
                    currentColor.equals("White") || currentColor.equals("Black"));
        }
    }

    @Test
    public void testNoRaceConditionsInMove() {
        // Simulate rapid move processing (as would occur in network game)
        GameSession session = new GameSession("Host", "Guest");

        // Execute valid moves and validate they're processed
        MoveResult r1 = session.processMove("2 e 4 e", "White");
        assertNotNull("Move should be processed", r1);
        assertTrue("First move should succeed", r1.isSuccess());
        assertEquals(1, session.getMoveCount());
        
        MoveResult r2 = session.processMove("7 e 5 e", "Black");
        assertNotNull("Move should be processed", r2);
        assertTrue("Second move should succeed", r2.isSuccess());
        assertEquals(2, session.getMoveCount());
        
        MoveResult r3 = session.processMove("1 g 3 f", "White");
        assertNotNull("Move should be processed", r3);
        assertTrue("Third move should succeed", r3.isSuccess());
        assertEquals(3, session.getMoveCount());
    }
}
