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
        boolean playAgain = true;
        boolean quitRequested = false;
        while (playAgain) {
            board.resetBoard();
            currentPlayer = player1;
            int moveCount = 0;

            System.out.println("\n=== Chess Game Started ===");
            System.out.println(player1.getName() + " (White) vs " + player2.getName() + " (Black)");
            System.out.println("Neural Network AI is learning from board patterns...");
            System.out.println("Use coordinates 1-8 for rows and a-h for columns (e.g., 1 a 3 a)");

            boolean gameRunning = true;
            while (gameRunning) {
                board.displayBoard();
                String playerColor = (currentPlayer == player1) ? "White" : "Black";
                System.out.println(currentPlayer.getName() + "'s turn (" + playerColor + ") - Move #" + (moveCount + 1));

                MoveResult result = null;
                
                if (currentPlayer.isAI()) {
                    // Neural Network AI's turn
                    System.out.println("Neural Network AI is thinking...");
                    result = makeNNAIMove();
                    if (result == null) {
                        // Check for checkmate or stalemate
                        if (board.isCheckmate(playerColor)) {
                            System.out.println("\n*** CHECKMATE! ***");
                            System.out.println(currentPlayer.getName() + " has no legal moves and is in check!");
                            System.out.println(player1.getName() + " wins!");
                        } else if (board.isStalemate(playerColor)) {
                            System.out.println("\n*** STALEMATE! ***");
                            System.out.println("Game is a draw. " + currentPlayer.getName() + " has no legal moves but is not in check.");
                        }
                        board.displayBoard();
                        board.displayMoveHistory();
                        board.saveHistoryToFile(player1.getName(), player2.getName());
                        gameRunning = false;
                        continue;
                    }
                } else {
                    // Human's turn
                    System.out.println("Enter move (format: fromRow fromCol toRow toCol), 'undo', 'restart', 'history', or 'quit':");
                    System.out.println("Example: 1 a 3 a (moves piece from row 1, column a to row 3, column a)");

                    String input = scanner.nextLine().trim();
                    if (input.equalsIgnoreCase("quit")) {
                        System.out.println("Game ended. Thank you for playing!");
                        board.displayMoveHistory();
                        board.saveHistoryToFile(player1.getName(), player2.getName());
                        gameRunning = false;
                        quitRequested = true;
                    } else if (input.equalsIgnoreCase("history")) {
                        board.displayMoveHistory();
                        continue; // Don't switch player
                    } else if (input.equalsIgnoreCase("undo")) {
                        if (board.undoLastMove()) {
                            moveCount = Math.max(0, moveCount - 1);
                            if (board.canUndo()) {
                                board.undoLastMove();
                                moveCount = Math.max(0, moveCount - 1);
                            }
                            currentPlayer = player1;
                            System.out.println("Last moves undone.");
                        }
                        continue;
                    } else if (input.equalsIgnoreCase("restart")) {
                        board.resetBoard();
                        currentPlayer = player1;
                        moveCount = 0;
                        System.out.println("Game restarted.");
                        continue;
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
                        Player winningPlayer = currentPlayer;  // Remember who made the winning move
                        switchPlayer();
                        String opponentColor = playerColor.equals("White") ? "Black" : "White";
                        
                        // Check for checkmate or stalemate
                        if (board.isCheckmate(opponentColor)) {
                            System.out.println("\n*** CHECKMATE! ***");
                            System.out.println(player1.getName() + " (" + opponentColor + ") has no legal moves and is in check!");
                            System.out.println(winningPlayer.getName() + " wins!");
                            board.displayBoard();
                            board.displayMoveHistory();
                            board.saveHistoryToFile(player1.getName(), player2.getName());
                            gameRunning = false;
                        } else if (board.isStalemate(opponentColor)) {
                            System.out.println("\n*** STALEMATE! ***");
                            System.out.println("Game is a draw. " + currentPlayer.getName() + " has no legal moves but is not in check.");
                            board.displayBoard();
                            board.displayMoveHistory();
                            board.saveHistoryToFile(player1.getName(), player2.getName());
                            gameRunning = false;
                        } else if (result.isOpponentInCheck()) {
                            System.out.println("\n*** CHECK! *** " + opponentColor + " king is under attack!");
                        }
                    }
                }
            }
            if (quitRequested) {
                break;
            }
            playAgain = promptRestart();
        }
    }

    private boolean promptRestart() {
        System.out.println("Play again? (y/n)");
        String choice = scanner.nextLine().trim().toLowerCase();
        return choice.equals("y") || choice.equals("yes");
    }

    private MoveResult makeNNAIMove() {
        String playerColor = (currentPlayer == player1) ? "White" : "Black";
        NeuralNetworkAI.Move move = nnAI.selectBestMove(board.getInternalBoard());

        if (move == null) {
            System.out.println("Checkmate or stalemate! Game Over.");
            return null;
        }

        String promotionType = null;
        if (move.piece != null && move.piece.getType().equalsIgnoreCase("Pawn") && isPromotionRow(move.toRow, playerColor)) {
            promotionType = "Queen";
        }

        MoveResult result = board.movePiece(move.fromRow, move.fromCol, move.toRow, move.toCol, playerColor, promotionType);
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

            int fromRow = Integer.parseInt(parts[0]) - 1;  // Convert from 1-8 to 0-7
            int fromCol = convertLetterToCol(parts[1]);
            int toRow = Integer.parseInt(parts[2]) - 1;    // Convert from 1-8 to 0-7
            int toCol = convertLetterToCol(parts[3]);

            if (fromCol == -1 || toCol == -1) {
                System.out.println("Invalid column. Please use letters a-h.");
                return null;
            }
            
            if (fromRow < 0 || fromRow > 7 || toRow < 0 || toRow > 7) {
                System.out.println("Invalid row. Please use rows 1-8.");
                return null;
            }

            String promotionType = null;
            Piece movingPiece = board.getPiece(fromRow, fromCol);
            if (movingPiece != null && movingPiece.getType().equalsIgnoreCase("Pawn") && isPromotionRow(toRow, playerColor)) {
                promotionType = promptPromotionChoice();
            }

            MoveResult result = board.movePiece(fromRow, fromCol, toRow, toCol, playerColor, promotionType);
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

    private boolean isPromotionRow(int toRow, String playerColor) {
        return playerColor.equals("White") ? toRow == 7 : toRow == 0;
    }

    private String promptPromotionChoice() {
        System.out.println("Pawn promotion! Choose piece (Q, R, B, N):");
        String choice = scanner.nextLine().trim();
        if (choice.isEmpty()) {
            return "Queen";
        }
        return choice;
    }
}
