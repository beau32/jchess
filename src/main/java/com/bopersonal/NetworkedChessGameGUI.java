package com.bopersonal;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicInteger;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

public class NetworkedChessGameGUI {
    private Board board;
    private String localName;
    private String remoteName;
    private String localColor;
    private String remoteColor;
    private boolean isHost;
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private volatile boolean running;
    private volatile String currentColor;
    private AtomicInteger moveCount = new AtomicInteger(0);
    
    private ChessBoardGUI boardGUI;
    private JFrame frame;
    private JLabel statusLabel;
    private JTextArea chatArea;
    private boolean isProcessingMove = false;

    public NetworkedChessGameGUI(Socket socket, boolean isHost, String localName) throws IOException {
        this.socket = socket;
        this.isHost = isHost;
        this.localName = localName;
        this.board = new Board();
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.out = new PrintWriter(socket.getOutputStream(), true);

        // Exchange names (send local, then read remote)
        out.println(localName);
        this.remoteName = in.readLine();
        if (this.remoteName == null || this.remoteName.isEmpty()) {
            this.remoteName = "Remote";
        }

        this.localColor = isHost ? "White" : "Black";
        this.remoteColor = isHost ? "Black" : "White";
    }

    public void start() {
        SwingUtilities.invokeLater(() -> {
            createAndShowGUI();
        });
        
        currentColor = "White";
        running = true;
        moveCount.set(0);

        Thread listenerThread = new Thread(this::listenForMessages, "NetworkListener");
        listenerThread.setDaemon(true);
        listenerThread.start();
    }
    
    private void createAndShowGUI() {
        frame = new JFrame("Network Chess - " + localName + " (" + localColor + ") vs " + remoteName + " (" + remoteColor + ")");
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
        
        boolean localTurn = currentColor.equals(localColor);
        String statusText = localTurn ? 
            (localName + "'s turn (" + localColor + ") - Move #" + (moveCount.get() + 1)) :
            ("Waiting for " + remoteName + "'s move...");
        statusLabel = new JLabel(statusText);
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
        JButton chatButton = new JButton("Send Chat");
        chatButton.addActionListener(e -> sendChatMessage());
        JButton quitButton = new JButton("Quit");
        quitButton.addActionListener(e -> quitGame());
        buttonsPanel.add(undoButton);
        buttonsPanel.add(restartButton);
        buttonsPanel.add(historyButton);
        buttonsPanel.add(chatButton);
        buttonsPanel.add(quitButton);
        statusPanel.add(buttonsPanel, BorderLayout.EAST);
        
        frame.add(statusPanel, BorderLayout.SOUTH);
        
        // Chat area on the right
        JPanel chatPanel = new JPanel(new BorderLayout());
        chatPanel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 20));
        JLabel chatLabel = new JLabel("Chat");
        chatLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        chatPanel.add(chatLabel, BorderLayout.NORTH);
        
        chatArea = new JTextArea(15, 25);
        chatArea.setEditable(false);
        chatArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        JScrollPane chatScrollPane = new JScrollPane(chatArea);
        chatPanel.add(chatScrollPane, BorderLayout.CENTER);
        
        frame.add(chatPanel, BorderLayout.EAST);
        
        frame.pack();        // Increase window width by 20%
        Dimension currentSize = frame.getSize();
        frame.setSize((int)(currentSize.width * 1.2), currentSize.height);        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        
        updateStatus();
    }
    
    private void handleMove(int fromRow, int fromCol, int toRow, int toCol) {
        if (isProcessingMove || !running) {
            return;
        }
        
        boolean localTurn = currentColor.equals(localColor);
        if (!localTurn) {
            boardGUI.clearSelection();
            appendChat("Not your turn. Wait for opponent.", true);
            return;
        }
        
        isProcessingMove = true;
        
        String promotionType = null;
        Piece movingPiece = board.getPiece(fromRow, fromCol);
        if (movingPiece != null && movingPiece.getType().equalsIgnoreCase("Pawn") && isPromotionRow(toRow, localColor)) {
            promotionType = promptPromotionChoice();
        }
        
        MoveResult result = board.movePiece(fromRow, fromCol, toRow, toCol, localColor, promotionType);
        if (result.isSuccess()) {
            // Convert 0-7 indices to 1-8 for network transmission
            String moveStr = (fromRow + 1) + " " + convertColToLetter(fromCol) + " " + (toRow + 1) + " " + convertColToLetter(toCol);
            out.println("MOVE " + moveStr);
            if (out.checkError()) {
                appendChat("Failed to send move — connection may have dropped.", true);
                running = false;
                isProcessingMove = false;
                return;
            }
            
            moveCount.incrementAndGet();
            
            // Check if king was captured (game over)
            if (result.isKingCaptured()) {
                boardGUI.repaint();
                String message = localName + " (" + localColor + ") wins by capturing the king!\n\n*** CHECKMATE! ***";
                JOptionPane.showMessageDialog(frame, message, "Game Over", JOptionPane.INFORMATION_MESSAGE);
                out.println("WINNER " + localName);
                showHistory();
                String savedFile = board.saveHistoryToFile(localName, remoteName);
                if (savedFile != null) {
                    JOptionPane.showMessageDialog(frame, "Game history saved to: " + savedFile, "Game Saved", JOptionPane.INFORMATION_MESSAGE);
                }
                running = false;
                frame.dispose();
                isProcessingMove = false;
                return;
            }
            
            // Check if opponent is in check
            if (result.isOpponentInCheck()) {
                appendChat(remoteName + "'s king is under attack! CHECK!", true);
            }
            
            currentColor = toggleColor(currentColor);
            updateStatus();
            boardGUI.repaint();
        } else {
            boardGUI.clearSelection();
            JOptionPane.showMessageDialog(frame, "Invalid move. Try again.", "Invalid Move", JOptionPane.WARNING_MESSAGE);
        }
        isProcessingMove = false;
    }
    
    private void listenForMessages() {
        while (running) {
            try {
                String line = in.readLine();
                if (line == null) {
                    SwingUtilities.invokeLater(() -> {
                        if (isHost) {
                            appendChat("Opponent disconnected.", true);
                        } else {
                            appendChat("Host disconnected.", true);
                        }
                        JOptionPane.showMessageDialog(frame, "Connection lost.", "Network Error", JOptionPane.ERROR_MESSAGE);
                    });
                    running = false;
                    break;
                }
                
                if (line.equalsIgnoreCase("QUIT")) {
                    SwingUtilities.invokeLater(() -> {
                        appendChat("Opponent ended the game.", true);
                        JOptionPane.showMessageDialog(frame, "Opponent quit the game.", "Game Over", JOptionPane.INFORMATION_MESSAGE);
                        frame.dispose();
                    });
                    running = false;
                    break;
                } else if (line.startsWith("WINNER ")) {
                    String winner = line.substring(7);
                    SwingUtilities.invokeLater(() -> {
                        boardGUI.repaint();
                        String message = winner + " wins by capturing the king!\n\n*** CHECKMATE! ***";
                        JOptionPane.showMessageDialog(frame, message, "Game Over", JOptionPane.INFORMATION_MESSAGE);
                        showHistory();
                        String savedFile = board.saveHistoryToFile(localName, remoteName);
                        if (savedFile != null) {
                            JOptionPane.showMessageDialog(frame, "Game history saved to: " + savedFile, "Game Saved", JOptionPane.INFORMATION_MESSAGE);
                        }
                        frame.dispose();
                    });
                    running = false;
                    break;
                } else if (line.startsWith("MOVE ")) {
                    String mv = line.substring(5);
                    MoveResult result = processMove(mv, remoteColor);
                    if (result != null && result.isSuccess()) {
                        SwingUtilities.invokeLater(() -> {
                            appendChat("Opponent moved: " + mv, false);
                            moveCount.incrementAndGet();
                            
                            if (result.isKingCaptured()) {
                                boardGUI.repaint();
                                String message = remoteName + " (" + remoteColor + ") wins by capturing the king!\n\n*** CHECKMATE! ***";
                                JOptionPane.showMessageDialog(frame, message, "Game Over", JOptionPane.INFORMATION_MESSAGE);
                                showHistory();
                                String savedFile = board.saveHistoryToFile(localName, remoteName);
                                if (savedFile != null) {
                                    JOptionPane.showMessageDialog(frame, "Game history saved to: " + savedFile, "Game Saved", JOptionPane.INFORMATION_MESSAGE);
                                }
                                running = false;
                                frame.dispose();
                                return;
                            }
                            
                            if (result.isOpponentInCheck()) {
                                JOptionPane.showMessageDialog(frame, "CHECK! Your king is under attack!", "Check", JOptionPane.WARNING_MESSAGE);
                            }
                            
                            currentColor = toggleColor(currentColor);
                            updateStatus();
                            boardGUI.repaint();
                        });
                    } else {
                        SwingUtilities.invokeLater(() -> {
                            appendChat("Received invalid move from opponent: " + mv, true);
                        });
                    }
                } else if (line.startsWith("CHAT ")) {
                    String chatMessage = line.substring(5);
                    SwingUtilities.invokeLater(() -> {
                        appendChat(remoteName + ": " + chatMessage, false);
                    });
                }
            } catch (IOException e) {
                if (running) {
                    SwingUtilities.invokeLater(() -> {
                        appendChat("Connection lost: " + e.getMessage(), true);
                        JOptionPane.showMessageDialog(frame, "Network error: " + e.getMessage(), "Connection Error", JOptionPane.ERROR_MESSAGE);
                    });
                }
                running = false;
                break;
            }
        }
    }
    
    private MoveResult processMove(String input, String playerColor) {
        synchronized (board) {
            try {
                String[] parts = input.split(" ");
                if (parts.length != 4) {
                    return null;
                }

                int fromRow = Integer.parseInt(parts[0]);
                int fromCol = convertLetterToCol(parts[1]);
                int toRow = Integer.parseInt(parts[2]);
                int toCol = convertLetterToCol(parts[3]);

                if (fromCol == -1 || toCol == -1) {
                    return null;
                }

                return board.movePiece(fromRow, fromCol, toRow, toCol, playerColor);
            } catch (NumberFormatException e) {
                return null;
            }
        }
    }
    
    private void sendChatMessage() {
        String message = JOptionPane.showInputDialog(frame, "Enter chat message:", "Send Chat", JOptionPane.PLAIN_MESSAGE);
        if (message != null && !message.trim().isEmpty()) {
            out.println("CHAT " + message);
            if (out.checkError()) {
                appendChat("Failed to send chat message — connection may have dropped.", true);
                running = false;
            } else {
                appendChat("You: " + message, false);
            }
        }
    }
    
    private void appendChat(String message, boolean isSystem) {
        if (isSystem) {
            chatArea.append("[System] " + message + "\n");
        } else {
            chatArea.append(message + "\n");
        }
        chatArea.setCaretPosition(chatArea.getDocument().getLength());
    }
    
    private void updateStatus() {
        SwingUtilities.invokeLater(() -> {
            boolean localTurn = currentColor.equals(localColor);
            String statusText = localTurn ? 
                (localName + "'s turn (" + localColor + ") - Move #" + (moveCount.get() + 1)) :
                ("Waiting for " + remoteName + "'s move...");
            statusLabel.setText(statusText);
        });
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
            out.println("QUIT");
            if (out.checkError()) {
                appendChat("Unable to send quit to opponent — connection may be lost.", true);
            }
            appendChat("You ended the game.", true);
            showHistory();
            String savedFile = board.saveHistoryToFile(localName, remoteName);
            if (savedFile != null) {
                JOptionPane.showMessageDialog(frame, "Game history saved to: " + savedFile, "Game Saved", JOptionPane.INFORMATION_MESSAGE);
            }
            running = false;
            frame.dispose();
            System.exit(0);
        }
    }
    
    private int convertLetterToCol(String letter) {
        if (letter.length() != 1) return -1;
        char c = letter.toLowerCase().charAt(0);
        if (c >= 'a' && c <= 'h') return c - 'a';
        return -1;
    }
    
    private String convertColToLetter(int col) {
        return String.valueOf((char) ('a' + col));
    }
    
    private String toggleColor(String color) {
        return color.equals("White") ? "Black" : "White";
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
        JOptionPane.showMessageDialog(frame, "Undo is not supported in network games.", "Undo", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void restartGame() {
        JOptionPane.showMessageDialog(frame, "Restart is not supported in network games.", "Restart", JOptionPane.INFORMATION_MESSAGE);
    }
}
