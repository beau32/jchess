package com.bopersonal;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * AI player for chess game.
 * Implements basic move selection using heuristics.
 */
public class AI {
    private String color;
    private Random random;
    private Difficulty difficulty;
    private static final int[] PIECE_VALUES = {
        0,     // Empty
        1,     // Pawn
        5,     // Rook
        3,     // Knight
        3,     // Bishop
        9,     // Queen
        0      // King
    };

    public AI(String color) {
        this(color, Difficulty.HARD);
    }

    public AI(String color, Difficulty difficulty) {
        this.color = color;
        this.random = new Random();
        this.difficulty = difficulty;
    }

    /**
     * Generates all legal moves for the AI.
     * @param board the chess board
     * @return list of all legal moves as Move objects
     */
    public List<Move> generateLegalMoves(Piece[][] board) {
        List<Move> legalMoves = new ArrayList<>();

        for (int fromRow = 0; fromRow < 8; fromRow++) {
            for (int fromCol = 0; fromCol < 8; fromCol++) {
                Piece piece = board[fromRow][fromCol];
                
                // Check if piece belongs to AI
                if (piece != null && piece.getColor().equals(color)) {
                    // Try all possible destination squares
                    for (int toRow = 0; toRow < 8; toRow++) {
                        for (int toCol = 0; toCol < 8; toCol++) {
                            if (isValidMove(board, fromRow, fromCol, toRow, toCol, piece)) {
                                Move move = new Move(fromRow, fromCol, toRow, toCol, piece);
                                legalMoves.add(move);
                            }
                        }
                    }
                }
            }
        }

        return legalMoves;
    }

    /**
     * Checks if a move is valid for the piece.
     */
    private boolean isValidMove(Piece[][] board, int fromRow, int fromCol, int toRow, int toCol, Piece piece) {
        // Can't move to same square
        if (fromRow == toRow && fromCol == toCol) {
            return false;
        }

        // Can't move out of bounds
        if (toRow < 0 || toRow > 7 || toCol < 0 || toCol > 7) {
            return false;
        }

        // Can't capture own piece
        if (board[toRow][toCol] != null && board[toRow][toCol].getColor().equals(color)) {
            return false;
        }

        // Check if move is legal for the piece type
        if (!piece.isLegalMove(fromRow, fromCol, toRow, toCol, board)) {
            return false;
        }

        // Prevent moves that leave the AI's king in check
        return Board.isMoveSafe(board, fromRow, fromCol, toRow, toCol, color);
    }

    /**
     * Selects the best move using a combination of heuristics.
     * @param board the chess board
     * @return the selected move, or null if no legal moves exist
     */
    public Move selectBestMove(Piece[][] board) {
        List<Move> legalMoves = generateLegalMoves(board);

        if (legalMoves.isEmpty()) {
            return null;
        }

        if (difficulty == Difficulty.EASY) {
            return pickRandomMove(legalMoves);
        }

        // Strategy: Prioritize capturing pieces, then threatening pieces, then random moves
        Move bestMove = findCapturingMove(board, legalMoves);
        if (bestMove != null) {
            return bestMove;
        }

        if (difficulty == Difficulty.HARD) {
            bestMove = findThreateningMove(board, legalMoves);
            if (bestMove != null) {
                return bestMove;
            }
        }

        return pickRandomMove(legalMoves);
    }

    private Move pickRandomMove(List<Move> legalMoves) {
        return legalMoves.get(random.nextInt(legalMoves.size()));
    }

    /**
     * Finds a move that captures an opponent's piece.
     */
    private Move findCapturingMove(Piece[][] board, List<Move> moves) {
        Move bestCapture = null;
        int maxValue = 0;

        for (Move move : moves) {
            if (board[move.toRow][move.toCol] != null) {
                Piece capturedPiece = board[move.toRow][move.toCol];
                int value = getPieceValue(capturedPiece.getType());
                
                if (value > maxValue) {
                    maxValue = value;
                    bestCapture = move;
                }
            }
        }

        return bestCapture;
    }

    /**
     * Finds a move that puts a piece under attack.
     */
    private Move findThreateningMove(Piece[][] board, List<Move> moves) {
        String opponentColor = color.equals("White") ? "Black" : "White";

        for (Move move : moves) {
            // Simulate the move
            Piece movedPiece = board[move.fromRow][move.fromCol];
            Piece capturedPiece = board[move.toRow][move.toCol];
            board[move.toRow][move.toCol] = movedPiece;
            board[move.fromRow][move.fromCol] = null;

            // Check if any opponent piece is under attack
            boolean threatens = canAttackOpponentPiece(board, move.toRow, move.toCol, opponentColor);

            // Undo the move
            board[move.fromRow][move.fromCol] = movedPiece;
            board[move.toRow][move.toCol] = capturedPiece;

            if (threatens) {
                return move;
            }
        }

        return null;
    }

    /**
     * Checks if the piece at the given position can attack any opponent piece.
     */
    private boolean canAttackOpponentPiece(Piece[][] board, int row, int col, String opponentColor) {
        Piece piece = board[row][col];

        for (int targetRow = 0; targetRow < 8; targetRow++) {
            for (int targetCol = 0; targetCol < 8; targetCol++) {
                if (board[targetRow][targetCol] != null && 
                    board[targetRow][targetCol].getColor().equals(opponentColor) &&
                    piece.isLegalMove(row, col, targetRow, targetCol, board)) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Gets the value of a piece for heuristic evaluation.
     */
    private int getPieceValue(String pieceType) {
        switch (pieceType) {
            case "Pawn":
                return 1;
            case "Knight":
                return 3;
            case "Bishop":
                return 3;
            case "Rook":
                return 5;
            case "Queen":
                return 9;
            case "King":
                return 0;
            default:
                return 0;
        }
    }

    /**
     * Inner class to represent a move.
     */
    public static class Move {
        public int fromRow;
        public int fromCol;
        public int toRow;
        public int toCol;
        public Piece piece;

        public Move(int fromRow, int fromCol, int toRow, int toCol, Piece piece) {
            this.fromRow = fromRow;
            this.fromCol = fromCol;
            this.toRow = toRow;
            this.toCol = toCol;
            this.piece = piece;
        }
    }

    public String getColor() {
        return color;
    }
}
