package com.bopersonal;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Headless game engine that manages board state and move validation.
 * Used by both CLI and GUI network games to ensure consistent rule enforcement.
 * Acts as the single source of truth for move validation and game state.
 */
public class GameSession {
    private Board board;
    private volatile String currentColor;
    private AtomicInteger moveCount;
    private String whitePlayer;
    private String blackPlayer;

    public GameSession(String whitePlayer, String blackPlayer) {
        this.board = new Board();
        this.currentColor = "White";
        this.moveCount = new AtomicInteger(0);
        this.whitePlayer = whitePlayer;
        this.blackPlayer = blackPlayer;
    }

    /**
     * Process a move from the given player. Validates and applies it to the board.
     * @param moveInput Format: "fromRow fromCol toRow toCol" (e.g., "1 a 3 a")
     * @param playerColor The color of the player making the move (White or Black)
     * @return MoveResult indicating success/failure and game state
     */
    public synchronized MoveResult processMove(String moveInput, String playerColor) {
        // Validate it's the correct player's turn
        if (!currentColor.equals(playerColor)) {
            return new MoveResult(false, false, false, null, null);
        }

        try {
            String[] parts = moveInput.trim().split("\\s+");
            if (parts.length != 4) {
                return new MoveResult(false, false, false, null, null);
            }

            int fromRow = Integer.parseInt(parts[0]) - 1;  // Convert from 1-8 to 0-7
            int fromCol = convertLetterToCol(parts[1]);
            int toRow = Integer.parseInt(parts[2]) - 1;    // Convert from 1-8 to 0-7
            int toCol = convertLetterToCol(parts[3]);

            if (fromCol == -1 || toCol == -1) {
                return new MoveResult(false, false, false, null, null);
            }

            if (fromRow < 0 || fromRow > 7 || toRow < 0 || toRow > 7) {
                return new MoveResult(false, false, false, null, null);
            }

            // Execute the move on the board
            MoveResult result = board.movePiece(fromRow, fromCol, toRow, toCol, playerColor);
            
            if (result.isSuccess()) {
                moveCount.incrementAndGet();
                // Toggle turn to the other player
                currentColor = currentColor.equals("White") ? "Black" : "White";
            }

            return result;
        } catch (NumberFormatException e) {
            return new MoveResult(false, false, false, null, null);
        }
    }

    /**
     * Get the current board state
     */
    public Board getBoard() {
        return board;
    }

    /**
     * Get the current player's color
     */
    public String getCurrentColor() {
        return currentColor;
    }

    /**
     * Get the move count
     */
    public int getMoveCount() {
        return moveCount.get();
    }

    /**
     * Convert column letter (a-h) to index (0-7)
     */
    private int convertLetterToCol(String letter) {
        if (letter.length() != 1) {
            return -1;
        }
        char c = letter.toLowerCase().charAt(0);
        if (c >= 'a' && c <= 'h') {
            return c - 'a';
        }
        return -1;
    }

    /**
     * Reset the game session
     */
    public synchronized void reset() {
        board.resetBoard();
        currentColor = "White";
        moveCount.set(0);
    }

    /**
     * Check if game is over (checkmate or stalemate)
     */
    public boolean isGameOver() {
        String opponentColor = currentColor.equals("White") ? "Black" : "White";
        return board.isCheckmate(opponentColor) || board.isStalemate(opponentColor);
    }
}
