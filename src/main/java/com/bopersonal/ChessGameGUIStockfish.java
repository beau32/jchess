package com.bopersonal;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.io.IOException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

public class ChessGameGUIStockfish {
    private final Board board;
    private final Player player1;
    private final Player player2;
    private Player currentPlayer;
    private final StockfishEngine engine;
    private ChessBoardGUI boardGUI;
    private JFrame frame;
    private JLabel statusLabel;
    private JLabel timerLabel;
    private int moveCount = 0;
    private boolean isProcessingMove = false;
    private GameTimer gameTimer;
    private volatile boolean gameRunning = true;

    public ChessGameGUIStockfish(Player player1, Player player2, Difficulty difficulty) throws IOException {
        this.player1 = player1;
        this.player2 = player2;
        this.currentPlayer = player1;
        this.board = new Board();
        this.engine = new StockfishEngine(difficulty);
        this.gameTimer = null;
    }

    public void setTimer(GameTimer timer) {
        this.gameTimer = timer;
    }

    public void startGame() {
        SwingUtilities.invokeLater(this::createAndShowGUI);
    }

    private void createAndShowGUI() {
        frame = new JFrame("Chess Game - " + player1.getName() + " vs " + player2.getName());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        boardGUI = new ChessBoardGUI(board);
        boardGUI.setMoveListener((fromRow, fromCol, toRow, toCol) -> handleMove(fromRow, fromCol, toRow, toCol));

        JPanel boardPanel = new JPanel();
        boardPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        boardPanel.add(boardGUI);
        frame.add(boardPanel, BorderLayout.CENTER);

        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        String playerColor = (currentPlayer == player1) ? "White" : "Black";
        statusLabel = new JLabel(currentPlayer.getName() + "'s turn (" + playerColor + ") - Move #" + (moveCount + 1));
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        statusPanel.add(statusLabel, BorderLayout.WEST);

        timerLabel = new JLabel();
        timerLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        if (gameTimer != null) {
            timerLabel.setText(player1.getName() + " (W): " + gameTimer.getFormattedWhiteTime() + "  |  " +
                             player2.getName() + " (B): " + gameTimer.getFormattedBlackTime());
        }

        JPanel buttonsPanel = new JPanel(new BorderLayout());
        JPanel actionButtonsPanel = new JPanel();
        JButton undoButton = new JButton("Undo");
        undoButton.addActionListener(e -> undoMove());
        JButton restartButton = new JButton("Restart");
        restartButton.addActionListener(e -> restartGame());
        JButton historyButton = new JButton("Show History");
        historyButton.addActionListener(e -> showHistory());
        JButton quitButton = new JButton("Quit");
        quitButton.addActionListener(e -> quitGame());
        actionButtonsPanel.add(undoButton);
        actionButtonsPanel.add(restartButton);
        actionButtonsPanel.add(historyButton);
        actionButtonsPanel.add(quitButton);
        if (gameTimer != null) {
            buttonsPanel.add(timerLabel, BorderLayout.WEST);
        }
        buttonsPanel.add(actionButtonsPanel, BorderLayout.CENTER);
        statusPanel.add(buttonsPanel, BorderLayout.EAST);

        frame.add(statusPanel, BorderLayout.SOUTH);

        frame.pack();
        // Increase window width by 20%
        Dimension currentSize = frame.getSize();
        frame.setSize((int)(currentSize.width * 1.2), currentSize.height);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        if (gameTimer != null) {
            gameTimer.start();
            gameTimer.switchPlayer(true);
            startTimerUpdateThread();
        }

        if (currentPlayer.isAI()) {
            scheduleEngineMove();
        }
    }

    private void handleMove(int fromRow, int fromCol, int toRow, int toCol) {
        if (isProcessingMove || currentPlayer.isAI()) {
            return;
        }

        isProcessingMove = true;
        String playerColor = (currentPlayer == player1) ? "White" : "Black";

        String promotionType = null;
        Piece movingPiece = board.getPiece(fromRow, fromCol);
        if (movingPiece != null && movingPiece.getType().equalsIgnoreCase("Pawn") && isPromotionRow(toRow, playerColor)) {
            promotionType = promptPromotionChoice();
        }

        MoveResult result = board.movePiece(fromRow, fromCol, toRow, toCol, playerColor, promotionType);
        if (result.isSuccess()) {
            moveCount++;
            if (result.isKingCaptured()) {
                boardGUI.repaint();
                String message = currentPlayer.getName() + " (" + playerColor + ") wins by capturing the king!\n\n*** CHECKMATE! ***";
                handleGameOver(message);
                isProcessingMove = false;
                return;
            }

            Player winningPlayer = currentPlayer;
            switchPlayer();
            String opponentColor = playerColor.equals("White") ? "Black" : "White";
            
            // Check for checkmate or stalemate
            if (board.isCheckmate(opponentColor)) {
                boardGUI.repaint();
                String message = "*** CHECKMATE! ***\n\n" + currentPlayer.getName() + " (" + opponentColor + ") has no legal moves and is in check!\n" + winningPlayer.getName() + " wins!";
                handleGameOver(message);
                isProcessingMove = false;
                return;
            } else if (board.isStalemate(opponentColor)) {
                boardGUI.repaint();
                String message = "*** STALEMATE! ***\n\nGame is a draw. " + currentPlayer.getName() + " has no legal moves but is not in check.";
                handleGameOver(message);
                isProcessingMove = false;
                return;
            } else {
                if (result.isOpponentInCheck()) {
                    JOptionPane.showMessageDialog(frame, "CHECK! " + opponentColor + " king is under attack!", "Check", JOptionPane.WARNING_MESSAGE);
                }
                updateStatus();
                boardGUI.repaint();

                if (currentPlayer.isAI()) {
                    scheduleEngineMove();
                }
            }
        } else {
            boardGUI.clearSelection();
            JOptionPane.showMessageDialog(frame, "Invalid move. Try again.", "Invalid Move", JOptionPane.WARNING_MESSAGE);
        }

        isProcessingMove = false;
    }

    private void scheduleEngineMove() {
        boardGUI.setEnabled(false);
        statusLabel.setText("Stockfish is thinking...");
        isProcessingMove = true;

        String sideToMove = currentPlayer == player1 ? "w" : "b";
        int fullmoveNumber = (moveCount / 2) + 1;
        String fen = board.toFEN(sideToMove, fullmoveNumber);

        new Thread(() -> {
            String bestMove = null;
            try {
                bestMove = engine.getBestMove(fen);
            } catch (IOException e) {
                bestMove = null;
            }
            final String finalMove = bestMove;
            SwingUtilities.invokeLater(() -> applyEngineMove(finalMove));
        }, "Stockfish-Worker").start();
    }

    private void applyEngineMove(String bestMove) {
        boardGUI.setEnabled(true);
        isProcessingMove = false;

        String playerColor = (currentPlayer == player1) ? "White" : "Black";
        
        if (bestMove == null) {
            String message;
            if (board.isCheckmate(playerColor)) {
                message = "*** CHECKMATE! ***\n\n" + currentPlayer.getName() + " has no legal moves and is in check!\n" + player1.getName() + " wins!";
            } else if (board.isStalemate(playerColor)) {
                message = "*** STALEMATE! ***\n\nGame is a draw. " + currentPlayer.getName() + " has no legal moves but is not in check.";
            } else {
                message = "Game Over.";
            }
            handleGameOver(message);
            return;
        }

        MoveResult result = applyUciMove(bestMove, playerColor);
        if (result == null || !result.isSuccess()) {
            handleGameOver("Stockfish returned an invalid move: " + bestMove);
            return;
        }

        moveCount++;
        if (result.isKingCaptured()) {
            boardGUI.repaint();
            String message = currentPlayer.getName() + " (" + playerColor + ") wins by capturing the king!\n\n*** CHECKMATE! ***";
            handleGameOver(message);
            return;
        }

        switchPlayer();
        String opponentColor = playerColor.equals("White") ? "Black" : "White";
        
        // Check for checkmate or stalemate
        if (board.isCheckmate(opponentColor)) {
            boardGUI.repaint();
            Player winningPlayer = playerColor.equals("White") ? player1 : player2;  // Player who moved and won
            String message = "*** CHECKMATE! ***\n\n" + currentPlayer.getName() + " (" + opponentColor + ") has no legal moves and is in check!\n" + winningPlayer.getName() + " wins!";
            handleGameOver(message);
            return;
        } else if (board.isStalemate(opponentColor)) {
            boardGUI.repaint();
            String message = "*** STALEMATE! ***\n\nGame is a draw. " + currentPlayer.getName() + " has no legal moves but is not in check.";
            handleGameOver(message);
            return;
        }

        if (result.isOpponentInCheck()) {
            JOptionPane.showMessageDialog(frame, "CHECK! " + opponentColor + " king is under attack!", "Check", JOptionPane.WARNING_MESSAGE);
        }

        updateStatus();
        boardGUI.repaint();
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

    private void switchPlayer() {
        currentPlayer = (currentPlayer == player1) ? player2 : player1;
        if (gameTimer != null) {
            boolean isWhiteActive = (currentPlayer == player1);
            gameTimer.switchPlayer(isWhiteActive);
        }
    }

    private void startTimerUpdateThread() {
        new Thread(() -> {
            while (gameRunning) {
                SwingUtilities.invokeLater(() -> {
                    if (gameTimer != null && timerLabel != null) {
                        timerLabel.setText(player1.getName() + " (W): " + gameTimer.getFormattedWhiteTime() + "  |  " +
                                         player2.getName() + " (B): " + gameTimer.getFormattedBlackTime());

                        if (gameTimer.isWhiteOutOfTime() || gameTimer.isBlackOutOfTime()) {
                            handleTimeExpiry();
                        }
                    }
                });
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }, "Timer-Update-Thread").start();
    }

    private void handleTimeExpiry() {
        gameRunning = false;
        if (gameTimer == null) {
            return;
        }

        String winner;
        String loser;
        if (gameTimer.isWhiteOutOfTime()) {
            winner = player2.getName();
            loser = player1.getName();
        } else {
            winner = player1.getName();
            loser = player2.getName();
        }

        String message = "Time expired!\n\n" + loser + " is out of time.\n" + winner + " wins!";
        handleGameOver(message);
    }

    private void updateStatus() {
        String playerColor = (currentPlayer == player1) ? "White" : "Black";
        statusLabel.setText(currentPlayer.getName() + "'s turn (" + playerColor + ") - Move #" + (moveCount + 1));
    }

    private void showHistory() {
        StringBuilder history = new StringBuilder("=== Move History ===\n\n");
        for (String move : board.getMoveHistory()) {
            history.append(move).append("\n");
        }

        JTextArea textArea = new JTextArea(history.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 300));

        JOptionPane.showMessageDialog(frame, scrollPane, "Move History", JOptionPane.INFORMATION_MESSAGE);
    }

    private void quitGame() {
        int result = JOptionPane.showConfirmDialog(frame, "Are you sure you want to quit?", "Quit Game", JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            showHistory();
            String savedFile = board.saveHistoryToFile(player1.getName(), player2.getName());
            if (savedFile != null) {
                JOptionPane.showMessageDialog(frame, "Game history saved to: " + savedFile, "Game Saved", JOptionPane.INFORMATION_MESSAGE);
            }
            engine.close();
            frame.dispose();
            System.exit(0);
        }
    }

    private void handleGameOver(String message) {
        JOptionPane.showMessageDialog(frame, message, "Game Over", JOptionPane.INFORMATION_MESSAGE);
        showHistory();
        String savedFile = board.saveHistoryToFile(player1.getName(), player2.getName());
        if (savedFile != null) {
            JOptionPane.showMessageDialog(frame, "Game history saved to: " + savedFile, "Game Saved", JOptionPane.INFORMATION_MESSAGE);
        }

        int result = JOptionPane.showConfirmDialog(frame, "Play again?", "Restart Game", JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            board.resetBoard();
            moveCount = 0;
            currentPlayer = player1;
            engine.newGame();
            updateStatus();
            boardGUI.repaint();
            isProcessingMove = false;

            if (currentPlayer.isAI()) {
                scheduleEngineMove();
            }
        } else {
            engine.close();
            frame.dispose();
        }
    }

    private void undoMove() {
        if (!board.canUndo()) {
            JOptionPane.showMessageDialog(frame, "No moves to undo.", "Undo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        if (board.undoLastMove()) {
            moveCount--;
            if (board.canUndo()) {
                board.undoLastMove();
                moveCount--;
            }
            switchPlayer();
            updateStatus();
            boardGUI.repaint();
        }
    }

    private void restartGame() {
        int result = JOptionPane.showConfirmDialog(frame, "Are you sure you want to restart the game?", "Restart Game", JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            board.resetBoard();
            moveCount = 0;
            currentPlayer = player1;
            engine.newGame();
            updateStatus();
            boardGUI.repaint();

            if (currentPlayer.isAI()) {
                scheduleEngineMove();
            }
        }
    }

    private boolean isPromotionRow(int toRow, String playerColor) {
        return playerColor.equals("White") ? toRow == 7 : toRow == 0;
    }

    private String promptPromotionChoice() {
        String[] options = {"Queen", "Rook", "Bishop", "Knight"};
        Object choice = JOptionPane.showInputDialog(
                frame,
                "Pawn promotion! Choose a piece:",
                "Pawn Promotion",
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                "Queen");
        return choice != null ? choice.toString() : "Queen";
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
}
