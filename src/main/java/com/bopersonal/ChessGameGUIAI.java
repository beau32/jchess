package com.bopersonal;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class ChessGameGUIAI {
    private Board board;
    private Player player1;
    private Player player2;
    private Player currentPlayer;
    private AI aiPlayer;
    private NeuralNetworkAI nnAI;
    private ChessBoardGUI boardGUI;
    private JFrame frame;
    private JLabel statusLabel;
    private JLabel timerLabel;
    private int moveCount = 0;
    private boolean isProcessingMove = false;
    private GameTimer gameTimer;
    private volatile boolean gameRunning = true;
    
    public ChessGameGUIAI(Player player1, Player player2, AI aiPlayer) {
        this.player1 = player1;
        this.player2 = player2;
        this.currentPlayer = player1;
        this.board = new Board();
        this.aiPlayer = aiPlayer;
        this.nnAI = null;
        this.gameTimer = null;
    }
    
    public ChessGameGUIAI(Player player1, Player player2, NeuralNetworkAI nnAI) {
        this.player1 = player1;
        this.player2 = player2;
        this.currentPlayer = player1;
        this.board = new Board();
        this.aiPlayer = null;
        this.nnAI = nnAI;
        this.gameTimer = null;
    }
    
    public void setTimer(GameTimer timer) {
        this.gameTimer = timer;
    }
    
    public void startGame() {
        SwingUtilities.invokeLater(() -> {
            createAndShowGUI();
        });
    }
    
    private void createAndShowGUI() {
        frame = new JFrame("Chess Game - " + player1.getName() + " vs " + player2.getName());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        
        // Create board GUI
        boardGUI = new ChessBoardGUI(board);
        boardGUI.setMoveListener((fromRow, fromCol, toRow, toCol) -> {
            handleMove(fromRow, fromCol, toRow, toCol);
        });
        
        // Add padding around board
        JPanel boardPanel = new JPanel();
        boardPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        boardPanel.add(boardGUI);
        frame.add(boardPanel, BorderLayout.CENTER);
        
        // Status panel
        JPanel statusPanel = new JPanel();
        statusPanel.setLayout(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        
        String playerColor = (currentPlayer == player1) ? "White" : "Black";
        statusLabel = new JLabel(currentPlayer.getName() + "'s turn (" + playerColor + ") - Move #" + (moveCount + 1));
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        statusPanel.add(statusLabel, BorderLayout.WEST);

        // Timer label
        timerLabel = new JLabel();
        timerLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        if (gameTimer != null) {
            timerLabel.setText(player1.getName() + " (W): " + gameTimer.getFormattedWhiteTime() + "  |  " +
                             player2.getName() + " (B): " + gameTimer.getFormattedBlackTime());
        }
        
        // Buttons panel with timer on the left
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
        
        // If AI starts first (Black), make AI move
        if (currentPlayer.isAI()) {
            scheduleAIMove();
        }
    }
    
    private void handleMove(int fromRow, int fromCol, int toRow, int toCol) {
        if (isProcessingMove || currentPlayer.isAI()) {
            return; // Don't process if already processing or it's AI's turn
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
            
            // Check if king was captured (game over)
            if (result.isKingCaptured()) {
                boardGUI.repaint();
                String message = currentPlayer.getName() + " (" + playerColor + ") wins by capturing the king!\n\n*** CHECKMATE! ***";
                handleGameOver(message);
                isProcessingMove = false;
                return;
            } else {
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
                    // Check if opponent is in check
                    if (result.isOpponentInCheck()) {
                        JOptionPane.showMessageDialog(frame, "CHECK! " + opponentColor + " king is under attack!", "Check", JOptionPane.WARNING_MESSAGE);
                    }
                    updateStatus();
                    boardGUI.repaint();
                    
                    // Schedule AI move after a short delay
                    if (currentPlayer.isAI()) {
                        scheduleAIMove();
                    }
                }
            }
        } else {
            boardGUI.clearSelection();
            JOptionPane.showMessageDialog(frame, "Invalid move. Try again.", "Invalid Move", JOptionPane.WARNING_MESSAGE);
        }
        isProcessingMove = false;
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
    
    private void scheduleAIMove() {
        // Disable board interaction temporarily
        boardGUI.setEnabled(false);
        statusLabel.setText("AI is thinking...");
        
        // Use a timer to give the GUI time to update before the AI calculates
        Timer timer = new Timer(500, e -> {
            makeAIMove();
            boardGUI.setEnabled(true);
        });
        timer.setRepeats(false);
        timer.start();
    }
    
    private void makeAIMove() {
        String playerColor = (currentPlayer == player1) ? "White" : "Black";
        
        // Get AI move (either from regular AI or neural network AI)
        int fromRow = -1, fromCol = -1, toRow = -1, toCol = -1;
        Piece movingPiece = null;
        
        if (aiPlayer != null) {
            AI.Move move = aiPlayer.selectBestMove(board.getInternalBoard());
            if (move == null) {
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
            fromRow = move.fromRow;
            fromCol = move.fromCol;
            toRow = move.toRow;
            toCol = move.toCol;
            movingPiece = move.piece;
        } else if (nnAI != null) {
            NeuralNetworkAI.Move move = nnAI.selectBestMove(board.getInternalBoard());
            if (move == null) {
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
            fromRow = move.fromRow;
            fromCol = move.fromCol;
            toRow = move.toRow;
            toCol = move.toCol;
            movingPiece = move.piece;
        }
        
        String promotionType = null;
        if (movingPiece != null && movingPiece.getType().equalsIgnoreCase("Pawn") && isPromotionRow(toRow, playerColor)) {
            promotionType = "Queen"; // AI always promotes to Queen
        }
        
        MoveResult result = board.movePiece(fromRow, fromCol, toRow, toCol, playerColor, promotionType);
        if (result.isSuccess()) {
            moveCount++;
            
            // Check if king was captured (game over)
            if (result.isKingCaptured()) {
                boardGUI.repaint();
                String message = currentPlayer.getName() + " (" + playerColor + ") wins by capturing the king!\n\n*** CHECKMATE! ***";
                handleGameOver(message);
            } else {
                switchPlayer();
                String opponentColor = playerColor.equals("White") ? "Black" : "White";
                
                // Check for checkmate or stalemate
                if (board.isCheckmate(opponentColor)) {
                    boardGUI.repaint();
                    String message = "*** CHECKMATE! ***\n\n" + currentPlayer.getName() + " (" + opponentColor + ") has no legal moves and is in check!\n" + player1.getName() + " wins!";
                    handleGameOver(message);
                } else if (board.isStalemate(opponentColor)) {
                    boardGUI.repaint();
                    String message = "*** STALEMATE! ***\n\nGame is a draw. " + currentPlayer.getName() + " has no legal moves but is not in check.";
                    handleGameOver(message);
                } else {
                    // Check if opponent is in check
                    if (result.isOpponentInCheck()) {
                        JOptionPane.showMessageDialog(frame, "CHECK! " + opponentColor + " king is under attack!", "Check", JOptionPane.WARNING_MESSAGE);
                    }
                    updateStatus();
                    boardGUI.repaint();
                }
            }
        }
    }
    
    private void switchPlayer() {
        currentPlayer = (currentPlayer == player1) ? player2 : player1;
        if (gameTimer != null) {
            boolean isWhiteActive = (currentPlayer == player1);
            gameTimer.switchPlayer(isWhiteActive);
        }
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
            updateStatus();
            boardGUI.repaint();
            isProcessingMove = false;

            if (currentPlayer.isAI()) {
                scheduleAIMove();
            }
        } else {
            frame.dispose();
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
    
    private void undoMove() {
        if (!board.canUndo()) {
            JOptionPane.showMessageDialog(frame, "No moves to undo.", "Undo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        if (board.undoLastMove()) {
            moveCount--;
            if (board.canUndo()) {
                // Undo AI move too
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
            updateStatus();
            boardGUI.repaint();
            
            // If AI starts first (shouldn't normally happen, but just in case)
            if (currentPlayer.isAI()) {
                scheduleAIMove();
            }
        }
    }
}
