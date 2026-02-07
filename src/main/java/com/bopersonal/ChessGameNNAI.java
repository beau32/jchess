package com.bopersonal;

import java.util.Scanner;

/**
 * Chess game logic for Neural Network AI vs Human gameplay.
 */
public class ChessGameNNAI {
    private Board board;
    private Player player1;
    private Player player2;
    private Player currentPlayer;
    private NeuralNetworkAI nnAI;
    private Scanner scanner;

    public ChessGameNNAI(Player player1, Player player2, NeuralNetworkAI nnAI) {
        this.player1 = player1;
        this.player2 = player2;
        this.currentPlayer = player1;
        this.board = new Board();
        this.nnAI = nnAI;
        this.scanner = new Scanner(System.in);
    }

    public void startGame() {
        System.out.println("\n=== Chess Game Started ===");
        System.out.println(player1.getName() + " (White) vs " + player2.getName() + " (Black)");
        System.out.println("Neural Network AI is learning from board patterns...");
        System.out.println("Use coordinates 0-7 for rows and columns (e.g., 1 a 3 a)");

        boolean gameRunning = true;
        int moveCount = 0;

        while (gameRunning) {
            board.displayBoard();
            String playerColor = (currentPlayer == player1) ? "White" : "Black";
            System.out.println(currentPlayer.getName() + "'s turn (" + playerColor + ") - Move #" + (moveCount + 1));

            MoveResult result = null;
            
            if (currentPlayer.isAI()) {
                // Neural Network AI's turn
                System.out.println("Neural Network AI is thinking...");
                result = makeNNAIMove();
            } else {
                // Human's turn
                System.out.println("Enter move (format: fromRow fromCol toRow toCol) or 'history' to view moves, or 'quit' to exit:");
                System.out.println("Example: 1 a 3 a (moves piece from row 1, column a to row 3, column a)");

                String input = scanner.nextLine().trim();
                if (input.equalsIgnoreCase("quit")) {
                    System.out.println("Game ended. Thank you for playing!");
                    board.displayMoveHistory();
                    board.saveHistoryToFile(player1.getName(), player2.getName());
                    gameRunning = false;
                } else if (input.equalsIgnoreCase("history")) {
                    board.displayMoveHistory();
                    continue; // Don't switch player
                } else {
                    result = processMove(input, playerColor);
                }
            }

            if (result != null && result.isSuccess()) {
                moveCount++;
                
                // Check if king was captured (game over)
                if (result.isKingCaptured()) {
                    board.displayBoard();
                    System.out.println("\n*** CHECKMATE! ***");
                    System.out.println(currentPlayer.getName() + " (" + playerColor + ") wins by capturing the king!");
                    board.displayMoveHistory();
                    board.saveHistoryToFile(player1.getName(), player2.getName());
                    gameRunning = false;
                } else {
                    // Check if opponent is in check
                    if (result.isOpponentInCheck()) {
                        String opponentColor = playerColor.equals("White") ? "Black" : "White";
                        System.out.println("\n*** CHECK! *** " + opponentColor + " king is under attack!");
                    }
                    switchPlayer();
                }
            }
        }
    }

    private MoveResult makeNNAIMove() {
        String playerColor = (currentPlayer == player1) ? "White" : "Black";
        NeuralNetworkAI.Move move = nnAI.selectBestMove(board.getInternalBoard());

        if (move == null) {
            System.out.println("Checkmate or stalemate! Game Over.");
            return null;
        }

        MoveResult result = board.movePiece(move.fromRow, move.fromCol, move.toRow, move.toCol, playerColor);
        if (result.isSuccess()) {
            System.out.println("Neural Network AI moved " + move.piece.getType() + " from [" + move.fromRow + 
                             convertColToLetter(move.fromCol) + "] to [" + move.toRow + 
                             convertColToLetter(move.toCol) + "]");
        }
        return result;
    }

    private MoveResult processMove(String input, String playerColor) {
        try {
            String[] parts = input.split(" ");
            if (parts.length != 4) {
                System.out.println("Invalid format. Please use: fromRow fromCol toRow toCol (e.g., 1 a 3 a)");
                return null;
            }

            int fromRow = Integer.parseInt(parts[0]);
            int fromCol = convertLetterToCol(parts[1]);
            int toRow = Integer.parseInt(parts[2]);
            int toCol = convertLetterToCol(parts[3]);

            if (fromCol == -1 || toCol == -1) {
                System.out.println("Invalid column. Please use letters a-h.");
                return null;
            }

            MoveResult result = board.movePiece(fromRow, fromCol, toRow, toCol, playerColor);
            if (result.isSuccess()) {
                System.out.println("Move successful!");
            }
            return result;
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter format: fromRow fromCol toRow toCol (e.g., 1 a 3 a)");
            return null;
        }
    }

    /**
     * Converts a letter column (a-h) to a numeric index (0-7).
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
     * Converts a column index (0-7) to a letter (a-h).
     */
    private String convertColToLetter(int col) {
        return String.valueOf((char) ('a' + col));
    }

    public void switchPlayer() {
        currentPlayer = (currentPlayer == player1) ? player2 : player1;
    }
}
