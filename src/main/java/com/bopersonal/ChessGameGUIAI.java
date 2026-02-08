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
    private int moveCount = 0;
    private boolean isProcessingMove = false;
    
    public ChessGameGUIAI(Player player1, Player player2, AI aiPlayer) {
        this.player1 = player1;
        this.player2 = player2;
        this.currentPlayer = player1;
        this.board = new Board();
        this.aiPlayer = aiPlayer;
        this.nnAI = null;
    }
    
    public ChessGameGUIAI(Player player1, Player player2, NeuralNetworkAI nnAI) {
        this.player1 = player1;
        this.player2 = player2;
        this.currentPlayer = player1;
        this.board = new Board();
        this.aiPlayer = null;
        this.nnAI = nnAI;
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
        
        // Buttons panel
        JPanel buttonsPanel = new JPanel();
        JButton undoButton = new JButton("Undo");
        undoButton.addActionListener(e -> undoMove());
        JButton restartButton = new JButton("Restart");
        restartButton.addActionListener(e -> restartGame());
        JButton historyButton = new JButton("Show History");
        historyButton.addActionListener(e -> showHistory());
        JButton quitButton = new JButton("Quit");
        quitButton.addActionListener(e -> quitGame());
        buttonsPanel.add(undoButton);
        buttonsPanel.add(restartButton);
        buttonsPanel.add(historyButton);
        buttonsPanel.add(quitButton);
        statusPanel.add(buttonsPanel, BorderLayout.EAST);
        
        frame.add(statusPanel, BorderLayout.SOUTH);
        
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        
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
                JOptionPane.showMessageDialog(frame, message, "Game Over", JOptionPane.INFORMATION_MESSAGE);
                showHistory();
                String savedFile = board.saveHistoryToFile(player1.getName(), player2.getName());
                if (savedFile != null) {
                    JOptionPane.showMessageDialog(frame, "Game history saved to: " + savedFile, "Game Saved", JOptionPane.INFORMATION_MESSAGE);
                }
                frame.dispose();
                isProcessingMove = false;
                return;
            } else {
                // Check if opponent is in check
                if (result.isOpponentInCheck()) {
                    String opponentColor = playerColor.equals("White") ? "Black" : "White";
                    JOptionPane.showMessageDialog(frame, "CHECK! " + opponentColor + " king is under attack!", "Check", JOptionPane.WARNING_MESSAGE);
                }
                switchPlayer();
                updateStatus();
                boardGUI.repaint();
                
                // Schedule AI move after a short delay
                if (currentPlayer.isAI()) {
                    scheduleAIMove();
                }
            }
        } else {
            boardGUI.clearSelection();
            JOptionPane.showMessageDialog(frame, "Invalid move. Try again.", "Invalid Move", JOptionPane.WARNING_MESSAGE);
        }
        isProcessingMove = false;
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
                JOptionPane.showMessageDialog(frame, "Checkmate or stalemate! Game Over.", "Game Over", JOptionPane.INFORMATION_MESSAGE);
                showHistory();
                String savedFile = board.saveHistoryToFile(player1.getName(), player2.getName());
                if (savedFile != null) {
                    JOptionPane.showMessageDialog(frame, "Game history saved to: " + savedFile, "Game Saved", JOptionPane.INFORMATION_MESSAGE);
                }
                frame.dispose();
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
                JOptionPane.showMessageDialog(frame, "Checkmate or stalemate! Game Over.", "Game Over", JOptionPane.INFORMATION_MESSAGE);
                showHistory();
                String savedFile = board.saveHistoryToFile(player1.getName(), player2.getName());
                if (savedFile != null) {
                    JOptionPane.showMessageDialog(frame, "Game history saved to: " + savedFile, "Game Saved", JOptionPane.INFORMATION_MESSAGE);
                }
                frame.dispose();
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
                JOptionPane.showMessageDialog(frame, message, "Game Over", JOptionPane.INFORMATION_MESSAGE);
                showHistory();
                String savedFile = board.saveHistoryToFile(player1.getName(), player2.getName());
                if (savedFile != null) {
                    JOptionPane.showMessageDialog(frame, "Game history saved to: " + savedFile, "Game Saved", JOptionPane.INFORMATION_MESSAGE);
                }
                frame.dispose();
            } else {
                // Check if opponent is in check
                if (result.isOpponentInCheck()) {
                    String opponentColor = playerColor.equals("White") ? "Black" : "White";
                    JOptionPane.showMessageDialog(frame, "CHECK! " + opponentColor + " king is under attack!", "Check", JOptionPane.WARNING_MESSAGE);
                }
                switchPlayer();
                updateStatus();
                boardGUI.repaint();
            }
        }
    }
    
    private void switchPlayer() {
        currentPlayer = (currentPlayer == player1) ? player2 : player1;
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
