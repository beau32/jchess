package com.bopersonal;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Board {
    private Piece[][] board;
    private List<String> moveHistory;

    public Board() {
        this.board = new Piece[8][8];
        this.moveHistory = new ArrayList<>();
        initializeBoard();
    }

    private void initializeBoard() {
        // Initialize white pieces
        board[0][0] = new Piece("Rook", "White");
        board[0][1] = new Piece("Knight", "White");
        board[0][2] = new Piece("Bishop", "White");
        board[0][3] = new Piece("Queen", "White");
        board[0][4] = new Piece("King", "White");
        board[0][5] = new Piece("Bishop", "White");
        board[0][6] = new Piece("Knight", "White");
        board[0][7] = new Piece("Rook", "White");
        for (int i = 0; i < 8; i++) {
            board[1][i] = new Piece("Pawn", "White");
        }

        // Initialize black pieces
        for (int i = 0; i < 8; i++) {
            board[6][i] = new Piece("Pawn", "Black");
        }
        board[7][0] = new Piece("Rook", "Black");
        board[7][1] = new Piece("Knight", "Black");
        board[7][2] = new Piece("Bishop", "Black");
        board[7][3] = new Piece("Queen", "Black");
        board[7][4] = new Piece("King", "Black");
        board[7][5] = new Piece("Bishop", "Black");
        board[7][6] = new Piece("Knight", "Black");
        board[7][7] = new Piece("Rook", "Black");
    }

    public void displayBoard() {
        displayColoredBoard();
    }

    /**
     * Display the board with colors (light and dark squares, colored pieces).
     */
    private void displayColoredBoard() {
        // ANSI Color codes
        final String RESET = "\u001B[0m";
        final String WHITE_TEXT = "\u001B[37m";      // White text
        final String BLACK_TEXT = "\u001B[30m";      // Black text
        final String LIGHT_BG = "\u001B[47m";        // Light gray background
        final String DARK_BG = "\u001B[100m";        // Dark gray background
        final String WHITE_PIECE_BG = "\u001B[107m"; // Bright white background for white pieces
        final String BLACK_PIECE_BG = "\u001B[40m";  // Black background for black pieces

        System.out.println("\n      a       b         c       d        e       f         g         h");
        System.out.println("   +--------+--------+--------+--------+--------+--------+--------+--------+");
        
        for (int row = 7; row >= 0; row--) {
            System.out.print(" " + row + " |");
            for (int col = 0; col < 8; col++) {
                boolean isLight = (row + col) % 2 == 0;
                String background = isLight ? LIGHT_BG : DARK_BG;
                
                Piece piece = board[row][col];
                String cellContent;
                String textColor;
                String pieceBackground;

                if (piece != null) {
                    String pieceSymbol = getPieceSymbol(piece.getType());
                    if (piece.getColor().equals("White")) {
                        // White pieces: white background with black text
                        pieceBackground = WHITE_PIECE_BG;
                        textColor = BLACK_TEXT;
                        cellContent = "   W" + pieceSymbol + "   ";
                    } else {
                        // Black pieces: black background with white text
                        pieceBackground = BLACK_PIECE_BG;
                        textColor = WHITE_TEXT;
                        cellContent = "   B" + pieceSymbol + "   ";
                    }
                    // Print piece with its own background color
                    System.out.print(pieceBackground + textColor + cellContent + RESET + "|");
                } else {
                    // Empty square uses board background
                    textColor = RESET;
                    cellContent = "        ";
                    System.out.print(background + textColor + cellContent + RESET + "|");
                }
            }
            System.out.println();
            System.out.println("   +--------+--------+--------+--------+--------+--------+--------+--------+");
        
        }
        System.out.println();
    }

    /**
     * Get the symbol for a piece type.
     */
    private String getPieceSymbol(String type) {
        switch (type.toLowerCase()) {
            case "pawn": return "P";
            case "knight": return "N";
            case "bishop": return "B";
            case "rook": return "R";
            case "queen": return "Q";
            case "king": return "K";
            default: return "?";
        }
    }

    public MoveResult movePiece(int fromRow, int fromCol, int toRow, int toCol, String playerColor) {
        // Validate positions
        if (!isValidPosition(fromRow, fromCol) || !isValidPosition(toRow, toCol)) {
            System.out.println("Error: Position out of bounds.");
            return new MoveResult(false, false, false, null, null);
        }

        // Check if there is a piece at the source position
        if (board[fromRow][fromCol] == null) {
            System.out.println("Error: No piece at position [" + fromRow + convertColToLetter(fromCol) + "].");
            return new MoveResult(false, false, false, null, null);
        }

        Piece piece = board[fromRow][fromCol];

        // Check if the piece belongs to the current player
        if (!piece.getColor().equals(playerColor)) {
            System.out.println("Error: That piece doesn't belong to you.");
            return new MoveResult(false, false, false, null, null);
        }

        // Check if destination has a friendly piece
        if (board[toRow][toCol] != null && board[toRow][toCol].getColor().equals(playerColor)) {
            System.out.println("Error: Cannot capture your own piece.");
            return new MoveResult(false, false, false, null, null);
        }

        // Check if the move is legal according to piece rules
        if (!piece.isLegalMove(fromRow, fromCol, toRow, toCol, board)) {
            System.out.println("Error: Illegal move for " + piece.getType() + ".");
            return new MoveResult(false, false, false, null, null);
        }

        // Capture enemy piece or move to empty square
        String capturedPiece = board[toRow][toCol] != null ? board[toRow][toCol].getType() : "none";
        boolean kingCaptured = capturedPiece.equalsIgnoreCase("King");
        
        board[toRow][toCol] = piece;
        board[fromRow][fromCol] = null;

        // Record the move using algebraic notation
        String fromCol_Letter = convertColToLetter(fromCol);
        String toCol_Letter = convertColToLetter(toCol);
        String moveNotation = playerColor.charAt(0) + "-" + piece.getType() + " from [" + fromRow + fromCol_Letter + "] to [" + toRow + toCol_Letter + "]";
        if (!capturedPiece.equals("none")) {
            moveNotation += " (captured " + capturedPiece + ")";
        }
        moveHistory.add(moveNotation);

        // Check if opponent's king is in check
        String opponentColor = playerColor.equals("White") ? "Black" : "White";
        boolean opponentInCheck = isKingInCheck(opponentColor);

        return new MoveResult(true, kingCaptured, opponentInCheck, capturedPiece, kingCaptured ? playerColor : null);
    }

    /**
     * Check if the king of the specified color is in check.
     */
    private boolean isKingInCheck(String kingColor) {
        // Find the king's position
        int kingRow = -1;
        int kingCol = -1;
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = board[row][col];
                if (piece != null && piece.getType().equalsIgnoreCase("King") && piece.getColor().equals(kingColor)) {
                    kingRow = row;
                    kingCol = col;
                    break;
                }
            }
            if (kingRow != -1) break;
        }

        // King not found (already captured)
        if (kingRow == -1) {
            return false;
        }

        // Check if any enemy piece can attack the king
        String enemyColor = kingColor.equals("White") ? "Black" : "White";
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = board[row][col];
                if (piece != null && piece.getColor().equals(enemyColor)) {
                    if (piece.isLegalMove(row, col, kingRow, kingCol, board)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    /**
     * Converts a column index (0-7) to a letter (a-h).
     */
    private String convertColToLetter(int col) {
        return String.valueOf((char) ('a' + col));
    }

    private boolean isValidPosition(int row, int col) {
        return row >= 0 && row < 8 && col >= 0 && col < 8;
    }

    public Piece getPiece(int row, int col) {
        if (isValidPosition(row, col)) {
            return board[row][col];
        }
        return null;
    }

    public List<String> getMoveHistory() {
        return new ArrayList<>(moveHistory);
    }

    public Piece[][] getInternalBoard() {
        return board;
    }

    public void displayMoveHistory() {
        if (moveHistory.isEmpty()) {
            System.out.println("No moves yet.");
        } else {
            System.out.println("\n=== Move History ===");
            for (int i = 0; i < moveHistory.size(); i++) {
                System.out.println((i + 1) + ". " + moveHistory.get(i));
            }
        }
    }

    /**
     * Saves the game history to a local file with timestamp as the filename.
     * @param player1Name Name of player 1
     * @param player2Name Name of player 2
     * @return The path of the saved file, or null if save failed
     */
    public String saveHistoryToFile(String player1Name, String player2Name) {
        if (moveHistory.isEmpty()) {
            System.out.println("No moves to save.");
            return null;
        }

        try {
            // Create history directory if it doesn't exist
            String historyDir = "game_history";
            Files.createDirectories(Paths.get(historyDir));

            // Generate timestamp filename
            LocalDateTime now = LocalDateTime.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
            String timestamp = now.format(formatter);
            String filename = historyDir + "/game_" + timestamp + ".txt";

            // Write to file
            try (FileWriter writer = new FileWriter(filename)) {
                writer.write("=== Chess Game History ===\n");
                writer.write("Date: " + now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + "\n");
                writer.write("Players: " + player1Name + " (White) vs " + player2Name + " (Black)\n");
                writer.write("Total Moves: " + moveHistory.size() + "\n\n");
                writer.write("=== Move History ===\n");
                for (int i = 0; i < moveHistory.size(); i++) {
                    writer.write((i + 1) + ". " + moveHistory.get(i) + "\n");
                }
            }

            System.out.println("Game history saved to: " + filename);
            return filename;
        } catch (IOException e) {
            System.out.println("Failed to save game history: " + e.getMessage());
            return null;
        }
    }
}