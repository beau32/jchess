package com.bopersonal;

/**
 * Result of a chess move operation containing status information.
 */
public class MoveResult {
    private boolean success;
    private boolean kingCaptured;
    private boolean opponentInCheck;
    private String capturedPieceType;
    private String winnerColor;
    
    public MoveResult(boolean success, boolean kingCaptured, boolean opponentInCheck, String capturedPieceType, String winnerColor) {
        this.success = success;
        this.kingCaptured = kingCaptured;
        this.opponentInCheck = opponentInCheck;
        this.capturedPieceType = capturedPieceType;
        this.winnerColor = winnerColor;
    }
    
    public boolean isSuccess() {
        return success;
    }
    
    public boolean isKingCaptured() {
        return kingCaptured;
    }
    
    public boolean isOpponentInCheck() {
        return opponentInCheck;
    }
    
    public String getCapturedPieceType() {
        return capturedPieceType;
    }
    
    public String getWinnerColor() {
        return winnerColor;
    }
}
