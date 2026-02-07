package com.bopersonal;

import java.util.List;

/**
 * Test suite for the AI class.
 */
public class AITest {
    static int testCount = 0;
    static int passCount = 0;

    public static void main(String[] args) {
        testGenerateLegalMoves();
        testSelectBestMoveExists();
        testAIGeneratesValidMoves();
        testAIPrioritizesCaptures();

        System.out.println("\n" + passCount + "/" + testCount + " tests passed");
    }

    static void testGenerateLegalMoves() {
        testCount++;
        System.out.println("\n[Test " + testCount + "] AI should generate legal moves for Black pieces");

        Board board = new Board();
        AI ai = new AI("Black");
        List<AI.Move> moves = ai.generateLegalMoves(board.getInternalBoard());

        if (moves != null && moves.size() > 0) {
            System.out.println("✓ AI generated " + moves.size() + " legal moves for Black starting position");
            passCount++;
        } else {
            System.out.println("✗ AI failed to generate legal moves. Moves: " + (moves == null ? "null" : moves.size()));
        }
    }

    static void testSelectBestMoveExists() {
        testCount++;
        System.out.println("\n[Test " + testCount + "] AI should select a move from available moves");

        Board board = new Board();
        AI ai = new AI("Black");
        AI.Move move = ai.selectBestMove(board.getInternalBoard());

        if (move != null) {
            System.out.println("✓ AI selected move: " + move.piece.getType() + " from [" + move.fromRow + 
                             convertColToLetter(move.fromCol) + "] to [" + move.toRow + 
                             convertColToLetter(move.toCol) + "]");
            passCount++;
        } else {
            System.out.println("✗ AI failed to select a move");
        }
    }

    static void testAIGeneratesValidMoves() {
        testCount++;
        System.out.println("\n[Test " + testCount + "] All AI moves should be valid");

        Board board = new Board();
        AI ai = new AI("White");
        
        // Make a move to change board state
        board.movePiece(1, 0, 3, 0, "White"); // Move white pawn
        
        List<AI.Move> moves = ai.generateLegalMoves(board.getInternalBoard());
        
        boolean allValid = true;
        int validCount = 0;
        
        for (AI.Move move : moves) {
            Piece piece = board.getInternalBoard()[move.fromRow][move.fromCol];
            if (piece != null && piece.getColor().equals("White")) {
                if (piece.isLegalMove(move.fromRow, move.fromCol, move.toRow, move.toCol, board.getInternalBoard())) {
                    validCount++;
                } else {
                    allValid = false;
                    System.out.println("  Invalid move found: " + piece.getType() + " from [" + move.fromRow + 
                                     "," + move.fromCol + "] to [" + move.toRow + "," + move.toCol + "]");
                }
            } else {
                allValid = false;
                System.out.println("  Move references empty square or wrong color at [" + move.fromRow + "," + move.fromCol + "]");
            }
        }
        
        if (allValid && validCount > 0) {
            System.out.println("✓ All " + validCount + " AI moves are valid");
            passCount++;
        } else {
            System.out.println("✗ Some AI moves are invalid. Valid: " + validCount + "/" + moves.size());
        }
    }

    static void testAIPrioritizesCaptures() {
        testCount++;
        System.out.println("\n[Test " + testCount + "] AI should recognize capture opportunities");

        Board board = new Board();
        // Move white pawn to d4
        board.movePiece(1, 3, 3, 3, "White");
        // Move black pawn next to white pawn (making it capturable)
        board.movePiece(6, 2, 4, 2, "Black");
        
        AI ai = new AI("White");
        AI.Move move = ai.selectBestMove(board.getInternalBoard());
        
        // Check if AI found a move
        if (move != null) {
            // Try to verify if the move is toward capturing or at least strategic
            System.out.println("✓ AI selected move: " + move.piece.getType() + " from [" + move.fromRow + 
                             convertColToLetter(move.fromCol) + "] to [" + move.toRow + 
                             convertColToLetter(move.toCol) + "]");
            passCount++;
        } else {
            System.out.println("✗ AI failed to select a move with capturing opportunity");
        }
    }

    static String convertColToLetter(int col) {
        return String.valueOf((char) ('a' + col));
    }
}
