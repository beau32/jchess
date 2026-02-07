package com.bopersonal;

public class PieceTest {
    private Piece[][] board;

    public void setUp() {
        board = new Piece[8][8];
    }

    public void testPawnForwardMove() {
        setUp();
        Piece whitePawn = new Piece("Pawn", "White");
        board[1][0] = whitePawn;
        
        assert whitePawn.isLegalMove(1, 0, 2, 0, board) : "White pawn should move forward one square";
    }

    public void testPawnInitialTwoSquareMove() {
        setUp();
        Piece whitePawn = new Piece("Pawn", "White");
        board[1][0] = whitePawn;
        
        assert whitePawn.isLegalMove(1, 0, 3, 0, board) : "White pawn should move forward two squares from starting position";
    }

    public void testRookHorizontalMove() {
        setUp();
        Piece rook = new Piece("Rook", "White");
        board[0][0] = rook;
        
        assert rook.isLegalMove(0, 0, 0, 7, board) : "Rook should move horizontally";
    }

    public void testKnightLMove() {
        setUp();
        Piece knight = new Piece("Knight", "White");
        board[0][0] = knight;
        
        assert knight.isLegalMove(0, 0, 2, 1, board) : "Knight should move in L-shape";
    }

    public void testBishopDiagonalMove() {
        setUp();
        Piece bishop = new Piece("Bishop", "White");
        board[0][0] = bishop;
        
        assert bishop.isLegalMove(0, 0, 7, 7, board) : "Bishop should move diagonally";
    }

    public void testQueenHorizontalMove() {
        setUp();
        Piece queen = new Piece("Queen", "White");
        board[0][0] = queen;
        
        assert queen.isLegalMove(0, 0, 0, 7, board) : "Queen should move horizontally";
    }

    public void testKingOneSquareMove() {
        setUp();
        Piece king = new Piece("King", "White");
        board[4][4] = king;
        
        assert king.isLegalMove(4, 4, 5, 5, board) : "King should move one square";
    }

    public static void main(String[] args) {
        PieceTest test = new PieceTest();
        try {
            test.testPawnForwardMove();
            System.out.println("✓ testPawnForwardMove passed");
            test.testPawnInitialTwoSquareMove();
            System.out.println("✓ testPawnInitialTwoSquareMove passed");
            test.testRookHorizontalMove();
            System.out.println("✓ testRookHorizontalMove passed");
            test.testKnightLMove();
            System.out.println("✓ testKnightLMove passed");
            test.testBishopDiagonalMove();
            System.out.println("✓ testBishopDiagonalMove passed");
            test.testQueenHorizontalMove();
            System.out.println("✓ testQueenHorizontalMove passed");
            test.testKingOneSquareMove();
            System.out.println("✓ testKingOneSquareMove passed");
            System.out.println("\nAll PieceTest tests passed!");
        } catch (AssertionError e) {
            System.err.println("Test failed: " + e.getMessage());
        }
    }
}
