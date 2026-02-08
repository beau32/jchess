package com.bopersonal;

/**
 * Represents the state of a move for undo functionality.
 */
public class MoveState {
    public final int fromRow;
    public final int fromCol;
    public final int toRow;
    public final int toCol;
    public final Piece movedPiece;
    public final Piece capturedPiece;
    public final boolean wasFirstMove;
    public final boolean wasCastling;
    public final int rookFromCol; // For castling undo
    public final int rookToCol;   // For castling undo
    public final String originalPieceType; // For promotion undo
    
    public MoveState(int fromRow, int fromCol, int toRow, int toCol, 
                     Piece movedPiece, Piece capturedPiece, boolean wasFirstMove,
                     boolean wasCastling, int rookFromCol, int rookToCol, String originalPieceType) {
        this.fromRow = fromRow;
        this.fromCol = fromCol;
        this.toRow = toRow;
        this.toCol = toCol;
        this.movedPiece = movedPiece;
        this.capturedPiece = capturedPiece;
        this.wasFirstMove = wasFirstMove;
        this.wasCastling = wasCastling;
        this.rookFromCol = rookFromCol;
        this.rookToCol = rookToCol;
        this.originalPieceType = originalPieceType;
    }
}
