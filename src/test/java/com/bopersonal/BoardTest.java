package com.bopersonal;

public class BoardTest {
    private Board board;

    public void setUp() {
        board = new Board();
    }

    public void testBoardInitialization() {
        setUp();
        assert board != null : "Board should be initialized";
    }

    public void testValidWhitePawnMove() {
        setUp();
        assert board.movePiece(1, 0, 3, 0, "White") : "White pawn should move from row 1 to row 3";
    }

    public void testMoveHistory() {
        setUp();
        board.movePiece(1, 0, 3, 0, "White");
        assert board.getMoveHistory().size() > 0 : "Move should be recorded in history";
    }

    public void testMoveRecording() {
        setUp();
        board.movePiece(1, 0, 3, 0, "White");
        String lastMove = board.getMoveHistory().get(0);
        assert lastMove.contains("Pawn") : "Move should contain piece information";
    }

    public static void main(String[] args) {
        BoardTest test = new BoardTest();
        try {
            test.testBoardInitialization();
            System.out.println("✓ testBoardInitialization passed");
            test.testValidWhitePawnMove();
            System.out.println("✓ testValidWhitePawnMove passed");
            test.testMoveHistory();
            System.out.println("✓ testMoveHistory passed");
            test.testMoveRecording();
            System.out.println("✓ testMoveRecording passed");
            System.out.println("\nAll BoardTest tests passed!");
        } catch (AssertionError e) {
            System.err.println("Test failed: " + e.getMessage());
        }
    }
}
