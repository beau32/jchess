package com.bopersonal;

public class Piece {
    private String type;
    private String color;
    private boolean hasMoved;

    public Piece(String type, String color) {
        this.type = type;
        this.color = color;
        this.hasMoved = false;
    }

    public String getType() {
        return type;
    }

    public String getColor() {
        return color;
    }

    public boolean hasMoved() {
        return hasMoved;
    }

    public void setMoved(boolean moved) {
        this.hasMoved = moved;
    }

    public void setType(String type) {
        this.type = type;
    }

    /**
     * Validates if a move is legal according to piece-specific rules.
     * @param fromRow source row
     * @param fromCol source column
     * @param toRow destination row
     * @param toCol destination column
     * @param board the chess board
     * @return true if the move is legal for this piece type
     */
    public boolean isLegalMove(int fromRow, int fromCol, int toRow, int toCol, Piece[][] board) {
        int rowDiff = Math.abs(toRow - fromRow);
        int colDiff = Math.abs(toCol - fromCol);

        switch (type) {
            case "Pawn":
                return isLegalPawnMove(fromRow, fromCol, toRow, toCol, board);
            case "Rook":
                return isLegalRookMove(fromRow, fromCol, toRow, toCol, board);
            case "Knight":
                return isLegalKnightMove(rowDiff, colDiff);
            case "Bishop":
                return isLegalBishopMove(fromRow, fromCol, toRow, toCol, board);
            case "Queen":
                return isLegalQueenMove(fromRow, fromCol, toRow, toCol, board);
            case "King":
                return isLegalKingMove(fromRow, fromCol, toRow, toCol, rowDiff, colDiff, board);
            default:
                return false;
        }
    }

    private boolean isLegalPawnMove(int fromRow, int fromCol, int toRow, int toCol, Piece[][] board) {
        int rowDiff = toRow - fromRow;
        int colDiff = Math.abs(toCol - fromCol);

        // White pawns move up (increasing row), Black pawns move down (decreasing row)
        int direction = color.equals("White") ? 1 : -1;
        int startRow = color.equals("White") ? 1 : 6;

        // Forward move (no capture)
        if (colDiff == 0) {
            if (rowDiff == direction && board[toRow][toCol] == null) {
                return true;
            }
            // Initial two-square move
            if (fromRow == startRow && rowDiff == 2 * direction && board[toRow][toCol] == null 
                && board[fromRow + direction][fromCol] == null) {
                return true;
            }
        }
        // Diagonal capture
        else if (colDiff == 1 && rowDiff == direction && board[toRow][toCol] != null 
                 && !board[toRow][toCol].getColor().equals(this.color)) {
            return true;
        }
        return false;
    }

    private boolean isLegalRookMove(int fromRow, int fromCol, int toRow, int toCol, Piece[][] board) {
        // Rook moves horizontally or vertically
        if (fromRow != toRow && fromCol != toCol) {
            return false;
        }
        return isPathClear(fromRow, fromCol, toRow, toCol, board);
    }

    private boolean isLegalKnightMove(int rowDiff, int colDiff) {
        // Knight moves in L-shape: 2 squares in one direction, 1 square perpendicular
        return (rowDiff == 2 && colDiff == 1) || (rowDiff == 1 && colDiff == 2);
    }

    private boolean isLegalBishopMove(int fromRow, int fromCol, int toRow, int toCol, Piece[][] board) {
        // Bishop moves diagonally
        if (Math.abs(toRow - fromRow) != Math.abs(toCol - fromCol)) {
            return false;
        }
        return isPathClear(fromRow, fromCol, toRow, toCol, board);
    }

    private boolean isLegalQueenMove(int fromRow, int fromCol, int toRow, int toCol, Piece[][] board) {
        // Queen moves like a rook or bishop
        int rowDiff = Math.abs(toRow - fromRow);
        int colDiff = Math.abs(toCol - fromCol);

        // Straight line (rook-like)
        if (fromRow == toRow || fromCol == toCol) {
            return isPathClear(fromRow, fromCol, toRow, toCol, board);
        }
        // Diagonal (bishop-like)
        if (rowDiff == colDiff) {
            return isPathClear(fromRow, fromCol, toRow, toCol, board);
        }
        return false;
    }

    private boolean isLegalKingMove(int fromRow, int fromCol, int toRow, int toCol, int rowDiff, int colDiff, Piece[][] board) {
        // Castling: king moves two squares horizontally
        if (rowDiff == 0 && colDiff == 2) {
            if (hasMoved) {
                return false;
            }

            int rookCol = toCol > fromCol ? 7 : 0;
            Piece rook = board[fromRow][rookCol];
            if (rook == null || !rook.getType().equalsIgnoreCase("Rook") || !rook.getColor().equals(color)) {
                return false;
            }
            if (rook.hasMoved()) {
                return false;
            }

            return isHorizontalPathClear(fromRow, fromCol, rookCol, board);
        }

        // King moves one square in any direction
        return rowDiff <= 1 && colDiff <= 1 && (rowDiff + colDiff > 0);
    }

    private boolean isHorizontalPathClear(int row, int fromCol, int toCol, Piece[][] board) {
        int step = Integer.compare(toCol, fromCol);
        int currentCol = fromCol + step;

        while (currentCol != toCol) {
            if (board[row][currentCol] != null) {
                return false;
            }
            currentCol += step;
        }
        return true;
    }

    /**
     * Checks if the path between two positions is clear (no pieces in the way).
     * Used for rook, bishop, and queen moves.
     */
    private boolean isPathClear(int fromRow, int fromCol, int toRow, int toCol, Piece[][] board) {
        int rowStep = Integer.compare(toRow, fromRow);
        int colStep = Integer.compare(toCol, fromCol);

        int currentRow = fromRow + rowStep;
        int currentCol = fromCol + colStep;

        while (currentRow != toRow || currentCol != toCol) {
            if (board[currentRow][currentCol] != null) {
                return false;
            }
            currentRow += rowStep;
            currentCol += colStep;
        }
        return true;
    }
}