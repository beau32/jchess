package com.bopersonal;

import java.io.IOException;
import java.util.Scanner;

public class ChessGameStockfish {
    private final Board board;
    private final Player player1;
    private final Player player2;
    private Player currentPlayer;
    private final StockfishEngine engine;
    private final Scanner scanner;

    public ChessGameStockfish(Player player1, Player player2, Difficulty difficulty) throws IOException {
        this.player1 = player1;
        this.player2 = player2;
        this.currentPlayer = player1;
        this.board = new Board();
        this.engine = new StockfishEngine(difficulty);
        this.scanner = new Scanner(System.in);
    }

    public void startGame() {
        boolean playAgain = true;
        boolean quitRequested = false;
        try {
            while (playAgain) {
                board.resetBoard();
                currentPlayer = player1;
                int moveCount = 0;
                engine.newGame();

                System.out.println("\n=== Chess Game Started ===");
                System.out.println(player1.getName() + " (White) vs " + player2.getName() + " (Black)");
                System.out.println("Use coordinates 1-8 for rows and a-h for columns (e.g., 1 a 3 a)");

                boolean gameRunning = true;
                while (gameRunning) {
                    board.displayBoard();
                    String playerColor = (currentPlayer == player1) ? "White" : "Black";
                    System.out.println(currentPlayer.getName() + "'s turn (" + playerColor + ") - Move #" + (moveCount + 1));

                    MoveResult result = null;

                    if (currentPlayer.isAI()) {
                        System.out.println("Stockfish is thinking...");
                        result = makeEngineMove(moveCount);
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
                            continue;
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
                            engine.newGame();
                            System.out.println("Game restarted.");
                            continue;
                        } else {
                            result = processMove(input, playerColor);
                        }
                    }

                    if (result != null && result.isSuccess()) {
                        moveCount++;

                        if (result.isKingCaptured()) {
                            board.displayBoard();
                            System.out.println("\n*** CHECKMATE! ***");
                            System.out.println(currentPlayer.getName() + " (" + playerColor + ") wins by capturing the king!");
                            board.displayMoveHistory();
                            board.saveHistoryToFile(player1.getName(), player2.getName());
                            gameRunning = false;
                        } else {
                            Player winningPlayer = currentPlayer;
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
        } finally {
            engine.close();
        }
    }

    private boolean promptRestart() {
        System.out.println("Play again? (y/n)");
        String choice = scanner.nextLine().trim().toLowerCase();
        return choice.equals("y") || choice.equals("yes");
    }

    private MoveResult makeEngineMove(int moveCount) {
        String playerColor = (currentPlayer == player1) ? "White" : "Black";
        String sideToMove = currentPlayer == player1 ? "w" : "b";
        int fullmoveNumber = (moveCount / 2) + 1;
        String fen = board.toFEN(sideToMove, fullmoveNumber);

        try {
            String bestMove = engine.getBestMove(fen);
            if (bestMove == null) {
                return null;
            }
            MoveResult result = applyUciMove(bestMove, playerColor);
            if (result != null && result.isSuccess()) {
                System.out.println("Stockfish moved: " + bestMove);
            } else {
                System.out.println("Stockfish returned an invalid move: " + bestMove);
            }
            return result;
        } catch (IOException e) {
            System.out.println("Error communicating with Stockfish: " + e.getMessage());
            return null;
        }
    }

    private MoveResult applyUciMove(String uci, String playerColor) {
        if (uci == null || uci.length() < 4) {
            return null;
        }
        int fromCol = uci.charAt(0) - 'a';
        int fromRow = uci.charAt(1) - '1';
        int toCol = uci.charAt(2) - 'a';
        int toRow = uci.charAt(3) - '1';

        if (fromCol < 0 || fromCol > 7 || toCol < 0 || toCol > 7 ||
            fromRow < 0 || fromRow > 7 || toRow < 0 || toRow > 7) {
            return null;
        }

        String promotionType = null;
        if (uci.length() >= 5) {
            promotionType = promotionFromChar(uci.charAt(4));
        }

        return board.movePiece(fromRow, fromCol, toRow, toCol, playerColor, promotionType);
    }

    private MoveResult processMove(String input, String playerColor) {
        try {
            String[] parts = input.split(" ");
            if (parts.length != 4) {
                System.out.println("Invalid format. Please use: fromRow fromCol toRow toCol (e.g., 1 a 3 a)");
                return null;
            }

            int fromRow = Integer.parseInt(parts[0]) - 1;
            int fromCol = convertLetterToCol(parts[1]);
            int toRow = Integer.parseInt(parts[2]) - 1;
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

    private String promotionFromChar(char promotion) {
        switch (Character.toLowerCase(promotion)) {
            case 'q':
                return "Queen";
            case 'r':
                return "Rook";
            case 'b':
                return "Bishop";
            case 'n':
                return "Knight";
            default:
                return "Queen";
        }
    }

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

    private void switchPlayer() {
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
