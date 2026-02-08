package com.bopersonal;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class Board {
    private Piece[][] board;
    private List<String> moveHistory;
    private Stack<MoveState> moveStates;

    public Board() {
        this.board = new Piece[8][8];
        this.moveHistory = new ArrayList<>();
        this.moveStates = new Stack<>();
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
            System.out.print(" " + (row + 1) + " |");
            for (int col = 0; col < 8; col++) {
                boolean isLight = (row + col) % 2 != 0;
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
        return movePiece(fromRow, fromCol, toRow, toCol, playerColor, null);
    }

    public MoveResult movePiece(int fromRow, int fromCol, int toRow, int toCol, String playerColor, String promotionType) {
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

        boolean isCastlingAttempt = isCastlingAttempt(piece, fromRow, fromCol, toRow, toCol);

        // Check if the move is legal according to piece rules
        if (!piece.isLegalMove(fromRow, fromCol, toRow, toCol, board)) {
            System.out.println("Error: Illegal move for " + piece.getType() + ".");
            return new MoveResult(false, false, false, null, null);
        }

        // Castling validation
        if (isCastlingAttempt) {
            if (!canCastle(piece, fromRow, fromCol, toRow, toCol, playerColor)) {
                System.out.println("Error: Castling not allowed.");
                return new MoveResult(false, false, false, null, null);
            }
        }

        // Prevent moves that leave the player's king in check (non-castling)
        if (!isCastlingAttempt && wouldLeaveKingInCheck(fromRow, fromCol, toRow, toCol, playerColor)) {
            List<String> attackers = getCheckingPiecesAfterMove(fromRow, fromCol, toRow, toCol, playerColor);
            if (attackers.isEmpty()) {
                System.out.println("Error: Move leaves your king in check.");
            } else {
                System.out.println("Error: Move leaves your king in check. Attacked by: " + String.join(", ", attackers));
            }
            return new MoveResult(false, false, false, null, null);
        }

        // Capture enemy piece or move to empty square
        String capturedPiece = board[toRow][toCol] != null ? board[toRow][toCol].getType() : "none";
        boolean kingCaptured = capturedPiece.equalsIgnoreCase("King");
        
        // Save move state for undo (before making the move)
        boolean wasFirstMove = !piece.hasMoved();
        Piece capturedPieceObj = board[toRow][toCol];
        String originalType = piece.getType();

        if (isCastlingAttempt) {
            int rookCol = toCol > fromCol ? 7 : 0;
            int rookToCol = toCol > fromCol ? 5 : 3;
            
            // Save castling move state
            moveStates.push(new MoveState(fromRow, fromCol, toRow, toCol, piece, null, wasFirstMove, true, rookCol, rookToCol, originalType));
            
            handleCastlingMove(piece, fromRow, fromCol, toRow, toCol);
        } else {
            // Save regular move state
            moveStates.push(new MoveState(fromRow, fromCol, toRow, toCol, piece, capturedPieceObj, wasFirstMove, false, -1, -1, originalType));
            
            board[toRow][toCol] = piece;
            board[fromRow][fromCol] = null;
            piece.setMoved(true);

            String promotionApplied = applyPromotionIfNeeded(piece, toRow, playerColor, promotionType);

            // Record the move using algebraic notation
            String fromCol_Letter = convertColToLetter(fromCol);
            String toCol_Letter = convertColToLetter(toCol);
            String moveNotation = playerColor.charAt(0) + "-" + piece.getType() + " from [" + fromRow + fromCol_Letter + "] to [" + toRow + toCol_Letter + "]";
            if (!capturedPiece.equals("none")) {
                moveNotation += " (captured " + capturedPiece + ")";
            }
            if (promotionApplied != null) {
                moveNotation += " (promoted to " + promotionApplied + ")";
            }
            moveHistory.add(moveNotation);
        }

        // Check if opponent's king is in check
        String opponentColor = playerColor.equals("White") ? "Black" : "White";
        boolean opponentInCheck = isKingInCheck(opponentColor);

        return new MoveResult(true, kingCaptured, opponentInCheck, capturedPiece, kingCaptured ? playerColor : null);
    }

    private boolean isCastlingAttempt(Piece piece, int fromRow, int fromCol, int toRow, int toCol) {
        return piece.getType().equalsIgnoreCase("King") && fromRow == toRow && Math.abs(toCol - fromCol) == 2;
    }

    private boolean canCastle(Piece king, int fromRow, int fromCol, int toRow, int toCol, String playerColor) {
        String castleType = toCol > fromCol ? "kingside" : "queenside";
        System.out.println("DEBUG: Checking " + castleType + " castling for " + playerColor);
        
        if (king.hasMoved()) {
            System.out.println("DEBUG: King has already moved");
            return false;
        }

        if (isKingInCheck(playerColor)) {
            System.out.println("DEBUG: King is currently in check");
            return false;
        }

        int rookCol = toCol > fromCol ? 7 : 0;
        System.out.println("DEBUG: Looking for rook at column " + rookCol);
        Piece rook = board[fromRow][rookCol];
        if (rook == null) {
            System.out.println("DEBUG: No rook found at column " + rookCol);
            return false;
        }
        if (!rook.getType().equalsIgnoreCase("Rook")) {
            System.out.println("DEBUG: Piece at " + rookCol + " is not a rook, it's a " + rook.getType());
            return false;
        }
        if (!rook.getColor().equals(playerColor)) {
            System.out.println("DEBUG: Rook color doesn't match");
            return false;
        }
        if (rook.hasMoved()) {
            System.out.println("DEBUG: Rook has already moved");
            return false;
        }

        // Ensure path between king and rook is clear
        int step = Integer.compare(rookCol, fromCol);
        System.out.println("DEBUG: Checking path from " + fromCol + " to " + rookCol);
        for (int col = fromCol + step; col != rookCol; col += step) {
            if (board[fromRow][col] != null) {
                System.out.println("DEBUG: Path blocked at column " + col + " by " + board[fromRow][col].getType());
                return false;
            }
        }

        // Ensure squares king passes through are not under attack
        String enemyColor = playerColor.equals("White") ? "Black" : "White";
        int kingStep = Integer.compare(toCol, fromCol);
        System.out.println("DEBUG: Checking attack on squares king passes through");
        for (int col = fromCol + kingStep; col != toCol + kingStep; col += kingStep) {
            System.out.println("DEBUG: Checking if column " + col + " is under attack");
            if (isSquareUnderAttack(board, fromRow, col, enemyColor)) {
                System.out.println("DEBUG: Column " + col + " is under attack!");
                return false;
            }
        }

        System.out.println("DEBUG: Castling is valid!");
        return true;
    }

    private void handleCastlingMove(Piece king, int fromRow, int fromCol, int toRow, int toCol) {
        int rookCol = toCol > fromCol ? 7 : 0;
        int rookToCol = toCol > fromCol ? 5 : 3;
        Piece rook = board[fromRow][rookCol];

        board[toRow][toCol] = king;
        board[fromRow][fromCol] = null;
        board[fromRow][rookToCol] = rook;
        board[fromRow][rookCol] = null;

        king.setMoved(true);
        if (rook != null) {
            rook.setMoved(true);
        }

        String moveNotation = toCol > fromCol ? "O-O" : "O-O-O";
        moveHistory.add(king.getColor().charAt(0) + "-" + moveNotation);
    }

    private String applyPromotionIfNeeded(Piece piece, int toRow, String playerColor, String promotionType) {
        if (!piece.getType().equalsIgnoreCase("Pawn")) {
            return null;
        }

        boolean isPromotionRow = playerColor.equals("White") ? toRow == 7 : toRow == 0;
        if (!isPromotionRow) {
            return null;
        }

        String normalized = normalizePromotionType(promotionType);
        piece.setType(normalized);
        piece.setMoved(true);
        return normalized;
    }

    private String normalizePromotionType(String promotionType) {
        if (promotionType == null) {
            return "Queen";
        }

        String value = promotionType.trim().toLowerCase();
        switch (value) {
            case "q":
            case "queen":
                return "Queen";
            case "r":
            case "rook":
                return "Rook";
            case "b":
            case "bishop":
                return "Bishop";
            case "n":
            case "knight":
                return "Knight";
            default:
                return "Queen";
        }
    }

    /**
     * Check if the king of the specified color is in check.
     */
    private boolean isKingInCheck(String kingColor) {
        return isKingInCheck(board, kingColor);
    }

    /**
     * Check if the king of the specified color is in check on a given board.
     */
    public static boolean isKingInCheck(Piece[][] boardState, String kingColor) {
        // Find the king's position
        int kingRow = -1;
        int kingCol = -1;
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = boardState[row][col];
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
            return true;
        }

        // Check if any enemy piece can attack the king
        String enemyColor = kingColor.equals("White") ? "Black" : "White";
        return isSquareUnderAttack(boardState, kingRow, kingCol, enemyColor);
    }

    public static boolean isSquareUnderAttack(Piece[][] boardState, int targetRow, int targetCol, String attackerColor) {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = boardState[row][col];
                if (piece == null || !piece.getColor().equals(attackerColor)) {
                    continue;
                }

                if (piece.getType().equalsIgnoreCase("Pawn")) {
                    int direction = piece.getColor().equals("White") ? 1 : -1;
                    if (targetRow == row + direction && Math.abs(targetCol - col) == 1) {
                        return true;
                    }
                    continue;
                }

                if (piece.getType().equalsIgnoreCase("King")) {
                    int rowDiff = Math.abs(targetRow - row);
                    int colDiff = Math.abs(targetCol - col);
                    if (rowDiff <= 1 && colDiff <= 1 && (rowDiff + colDiff > 0)) {
                        return true;
                    }
                    continue;
                }

                if (piece.isLegalMove(row, col, targetRow, targetCol, boardState)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Check if a move would leave the current player's king in check.
     */
    private boolean wouldLeaveKingInCheck(int fromRow, int fromCol, int toRow, int toCol, String playerColor) {
        Piece movedPiece = board[fromRow][fromCol];
        Piece capturedPiece = board[toRow][toCol];

        board[toRow][toCol] = movedPiece;
        board[fromRow][fromCol] = null;

        boolean inCheck = isKingInCheck(playerColor);

        board[fromRow][fromCol] = movedPiece;
        board[toRow][toCol] = capturedPiece;

        return inCheck;
    }

    private List<String> getCheckingPiecesAfterMove(int fromRow, int fromCol, int toRow, int toCol, String playerColor) {
        Piece movedPiece = board[fromRow][fromCol];
        Piece capturedPiece = board[toRow][toCol];

        board[toRow][toCol] = movedPiece;
        board[fromRow][fromCol] = null;

        List<String> attackers = getCheckingPieces(playerColor);

        board[fromRow][fromCol] = movedPiece;
        board[toRow][toCol] = capturedPiece;

        return attackers;
    }

    private List<String> getCheckingPieces(String kingColor) {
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
            if (kingRow != -1) {
                break;
            }
        }

        List<String> attackers = new ArrayList<>();
        if (kingRow == -1) {
            return attackers;
        }

        String enemyColor = kingColor.equals("White") ? "Black" : "White";
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = board[row][col];
                if (piece == null || !piece.getColor().equals(enemyColor)) {
                    continue;
                }

                boolean attacksKing = false;
                if (piece.getType().equalsIgnoreCase("Pawn")) {
                    int direction = piece.getColor().equals("White") ? 1 : -1;
                    attacksKing = (kingRow == row + direction && Math.abs(kingCol - col) == 1);
                } else if (piece.getType().equalsIgnoreCase("King")) {
                    int rowDiff = Math.abs(kingRow - row);
                    int colDiff = Math.abs(kingCol - col);
                    attacksKing = (rowDiff <= 1 && colDiff <= 1 && (rowDiff + colDiff > 0));
                } else {
                    attacksKing = piece.isLegalMove(row, col, kingRow, kingCol, board);
                }

                if (attacksKing) {
                    attackers.add(piece.getType() + " at " + formatSquare(row, col));
                }
            }
        }

        return attackers;
    }

    private String formatSquare(int row, int col) {
        return convertColToLetter(col) + String.valueOf(row + 1);
    }

    /**
     * Check if a move is safe (does not leave player's king in check).
     */
    public static boolean isMoveSafe(Piece[][] boardState, int fromRow, int fromCol, int toRow, int toCol, String playerColor) {
        Piece movingPiece = boardState[fromRow][fromCol];
        if (movingPiece != null && movingPiece.getType().equalsIgnoreCase("King") && fromRow == toRow && Math.abs(toCol - fromCol) == 2) {
            return canCastleOnBoard(boardState, fromRow, fromCol, toRow, playerColor);
        }

        Piece movedPiece = boardState[fromRow][fromCol];
        Piece capturedPiece = boardState[toRow][toCol];

        boardState[toRow][toCol] = movedPiece;
        boardState[fromRow][fromCol] = null;

        boolean inCheck = isKingInCheck(boardState, playerColor);

        boardState[fromRow][fromCol] = movedPiece;
        boardState[toRow][toCol] = capturedPiece;

        return !inCheck;
    }

    private static boolean canCastleOnBoard(Piece[][] boardState, int fromRow, int fromCol, int toCol, String playerColor) {
        Piece king = boardState[fromRow][fromCol];
        if (king == null || king.hasMoved()) {
            return false;
        }

        if (isKingInCheck(boardState, playerColor)) {
            return false;
        }

        int rookCol = toCol > fromCol ? 7 : 0;
        Piece rook = boardState[fromRow][rookCol];
        if (rook == null || !rook.getType().equalsIgnoreCase("Rook") || !rook.getColor().equals(playerColor)) {
            return false;
        }
        if (rook.hasMoved()) {
            return false;
        }

        int step = Integer.compare(rookCol, fromCol);
        for (int col = fromCol + step; col != rookCol; col += step) {
            if (boardState[fromRow][col] != null) {
                return false;
            }
        }

        String enemyColor = playerColor.equals("White") ? "Black" : "White";
        int kingStep = Integer.compare(toCol, fromCol);
        for (int col = fromCol + kingStep; col != toCol + kingStep; col += kingStep) {
            if (isSquareUnderAttack(boardState, fromRow, col, enemyColor)) {
                return false;
            }
        }

        return true;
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

    public String toFEN(String sideToMove, int fullmoveNumber) {
        StringBuilder fen = new StringBuilder();
        for (int row = 7; row >= 0; row--) {
            int empty = 0;
            for (int col = 0; col < 8; col++) {
                Piece piece = board[row][col];
                if (piece == null) {
                    empty++;
                    continue;
                }
                if (empty > 0) {
                    fen.append(empty);
                    empty = 0;
                }
                fen.append(getFenPieceChar(piece));
            }
            if (empty > 0) {
                fen.append(empty);
            }
            if (row > 0) {
                fen.append('/');
            }
        }

        String side = "w".equalsIgnoreCase(sideToMove) ? "w" : "b";
        String castling = getCastlingRights();
        if (castling.isEmpty()) {
            castling = "-";
        }
        int fullmove = Math.max(1, fullmoveNumber);

        fen.append(' ').append(side)
           .append(' ').append(castling)
           .append(" - 0 ")
           .append(fullmove);

        return fen.toString();
    }

    private String getCastlingRights() {
        StringBuilder rights = new StringBuilder();

        Piece whiteKing = board[0][4];
        if (isPiece(whiteKing, "King", "White") && !whiteKing.hasMoved()) {
            Piece rookH1 = board[0][7];
            Piece rookA1 = board[0][0];
            if (isPiece(rookH1, "Rook", "White") && !rookH1.hasMoved()) {
                rights.append('K');
            }
            if (isPiece(rookA1, "Rook", "White") && !rookA1.hasMoved()) {
                rights.append('Q');
            }
        }

        Piece blackKing = board[7][4];
        if (isPiece(blackKing, "King", "Black") && !blackKing.hasMoved()) {
            Piece rookH8 = board[7][7];
            Piece rookA8 = board[7][0];
            if (isPiece(rookH8, "Rook", "Black") && !rookH8.hasMoved()) {
                rights.append('k');
            }
            if (isPiece(rookA8, "Rook", "Black") && !rookA8.hasMoved()) {
                rights.append('q');
            }
        }

        return rights.toString();
    }

    private char getFenPieceChar(Piece piece) {
        char symbol;
        switch (piece.getType()) {
            case "Pawn":
                symbol = 'p';
                break;
            case "Knight":
                symbol = 'n';
                break;
            case "Bishop":
                symbol = 'b';
                break;
            case "Rook":
                symbol = 'r';
                break;
            case "Queen":
                symbol = 'q';
                break;
            case "King":
                symbol = 'k';
                break;
            default:
                symbol = '?';
                break;
        }
        return piece.getColor().equals("White") ? Character.toUpperCase(symbol) : symbol;
    }

    private boolean isPiece(Piece piece, String type, String color) {
        return piece != null && piece.getType().equals(type) && piece.getColor().equals(color);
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

    
    public boolean canUndo() {
        return !moveStates.isEmpty();
    }

    public boolean hasLegalMoves(String playerColor) {
        for (int fromRow = 0; fromRow < 8; fromRow++) {
            for (int fromCol = 0; fromCol < 8; fromCol++) {
                Piece piece = board[fromRow][fromCol];
                if (piece == null || !piece.getColor().equals(playerColor)) {
                    continue;
                }

                for (int toRow = 0; toRow < 8; toRow++) {
                    for (int toCol = 0; toCol < 8; toCol++) {
                        if (isValidMove(fromRow, fromCol, toRow, toCol, piece, playerColor)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private boolean isValidMove(int fromRow, int fromCol, int toRow, int toCol, Piece piece, String playerColor) {
        // Can't move to same square
        if (fromRow == toRow && fromCol == toCol) {
            return false;
        }

        // Can't move out of bounds
        if (toRow < 0 || toRow > 7 || toCol < 0 || toCol > 7) {
            return false;
        }

        // Can't capture own piece
        if (board[toRow][toCol] != null && board[toRow][toCol].getColor().equals(playerColor)) {
            return false;
        }

        // Check if move is legal for the piece type
        if (!piece.isLegalMove(fromRow, fromCol, toRow, toCol, board)) {
            return false;
        }

        // Prevent moves that leave the player's king in check
        return isMoveSafe(board, fromRow, fromCol, toRow, toCol, playerColor);
    }

    public boolean isStalemate(String playerColor) {
        return !hasLegalMoves(playerColor) && !isKingInCheck(playerColor);
    }

    public boolean isCheckmate(String playerColor) {
        return !hasLegalMoves(playerColor) && isKingInCheck(playerColor);
    }
    
    public boolean undoLastMove() {
        if (moveStates.isEmpty()) {
            System.out.println("No moves to undo.");
            return false;
        }
        
        MoveState lastMove = moveStates.pop();
        String movedType = lastMove.movedPiece != null ? lastMove.movedPiece.getType() : "Piece";
        String undoMessage = "Undo: " + movedType + " from " + formatSquare(lastMove.fromRow, lastMove.fromCol)
                + " to " + formatSquare(lastMove.toRow, lastMove.toCol);
        if (lastMove.wasCastling) {
            undoMessage += " (castling)";
        }
        System.out.println(undoMessage);
        
        if (lastMove.wasCastling) {
            Piece king = board[lastMove.toRow][lastMove.toCol];
            Piece rook = board[lastMove.toRow][lastMove.rookToCol];
            
            board[lastMove.fromRow][lastMove.fromCol] = king;
            board[lastMove.toRow][lastMove.toCol] = null;
            board[lastMove.fromRow][lastMove.rookFromCol] = rook;
            board[lastMove.toRow][lastMove.rookToCol] = null;
            
            if (lastMove.wasFirstMove && king != null) {
                king.setMoved(false);
            }
            if (rook != null) {
                rook.setMoved(false);
            }
        } else {
            Piece movedPiece = board[lastMove.toRow][lastMove.toCol];
            
            if (movedPiece != null && !movedPiece.getType().equals(lastMove.originalPieceType)) {
                movedPiece.setType(lastMove.originalPieceType);
            }
            
            board[lastMove.fromRow][lastMove.fromCol] = movedPiece;
            board[lastMove.toRow][lastMove.toCol] = lastMove.capturedPiece;
            
            if (lastMove.wasFirstMove && movedPiece != null) {
                movedPiece.setMoved(false);
            }
        }
        
        if (!moveHistory.isEmpty()) {
            moveHistory.remove(moveHistory.size() - 1);
        }

        moveHistory.add(undoMessage);
        
        return true;
    }
    
    /**
     * Reset the board to initial game state.
     */
    public void resetBoard() {
        // Clear the board
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                board[row][col] = null;
            }
        }
        
        // Clear history and states
        moveHistory.clear();
        moveStates.clear();
        
        // Reinitialize the board
        initializeBoard();
    }
}
