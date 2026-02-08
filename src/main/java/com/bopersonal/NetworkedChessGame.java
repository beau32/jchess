package com.bopersonal;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicInteger;

public class NetworkedChessGame {
    private Board board;
    private String localName;
    private String remoteName;
    private String localColor;
    private String remoteColor;
    private boolean isHost;
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private Scanner scanner;
    private volatile boolean running;
    private volatile String currentColor;
    private AtomicInteger moveCount = new AtomicInteger(0);

    public NetworkedChessGame(Socket socket, boolean isHost, String localName) throws IOException {
        this.socket = socket;
        this.isHost = isHost;
        this.localName = localName;
        this.scanner = new Scanner(System.in);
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
        System.out.println("\n=== Network Chess Game Started ===");
        System.out.println(localName + " (" + localColor + ") vs " + remoteName + " (" + remoteColor + ")");
        System.out.println("Use coordinates 1-8 for rows and a-h for columns.");
        currentColor = "White";
        running = true;
        moveCount.set(0);

        Thread listenerThread = new Thread(this::listenForMessages, "NetworkListener");
        listenerThread.setDaemon(true);
        listenerThread.start();

        while (running) {
            synchronized (board) {
                board.displayBoard();
            }

            boolean localTurn = currentColor.equals(localColor);
            if (localTurn) {
                System.out.println(localName + "'s turn (" + localColor + ") - Move #" + (moveCount.get() + 1));
                System.out.println("Enter move (format: fromRow fromCol toRow toCol), 'undo', 'restart', /message, 'history', or 'quit':");
            } else {
                System.out.println("Waiting for opponent's move... You can type /message, 'history', or 'quit':");
            }

            String input = scanner.nextLine().trim();
            if (!running) {
                break;
            }

            if (input.equalsIgnoreCase("quit")) {
                out.println("QUIT");
                if (out.checkError()) {
                    System.out.println("[Network] Unable to send quit to opponent — connection may be lost.");
                }
                System.out.println("You ended the game.");
                board.saveHistoryToFile(localName, remoteName);
                running = false;
                break;
            } else if (input.equalsIgnoreCase("history")) {
                board.displayMoveHistory();
                continue;
            } else if (input.equalsIgnoreCase("undo")) {
                System.out.println("Undo is not supported in network games.");
                continue;
            } else if (input.equalsIgnoreCase("restart")) {
                System.out.println("Restart is not supported in network games.");
                continue;
            } else if (input.startsWith("/")) {
                // Chat message
                String chatMessage = input.substring(1).trim();
                if (!chatMessage.isEmpty()) {
                    out.println("CHAT " + chatMessage);
                    if (out.checkError()) {
                        System.out.println("[Network] Failed to send chat message — connection may have dropped.");
                        running = false;
                        break;
                    }
                    System.out.println("[Chat] You: " + chatMessage);
                }
                continue;
            } else if (!currentColor.equals(localColor)) { 
                // Re-check turn status (may have changed due to listener thread)
                System.out.println("Not your turn. Use /message to chat while waiting.");
                continue;
            } else {
                MoveResult result = processMove(input, localColor);
                if (result != null && result.isSuccess()) {
                    out.println("MOVE " + input);
                    if (out.checkError()) {
                        System.out.println("[Network] Failed to send move — connection may have dropped.");
                        running = false;
                        break;
                    }
                    moveCount.incrementAndGet();

                    // Check if king was captured (game over)
                    if (result.isKingCaptured()) {
                        synchronized (board) {
                            board.displayBoard();
                        }
                        System.out.println("\n*** CHECKMATE! ***");
                        System.out.println(localName + " (" + localColor + ") wins by capturing the king!");
                        out.println("WINNER " + localName);
                        board.displayMoveHistory();
                        board.saveHistoryToFile(localName, remoteName);
                        running = false;
                        break;
                    }

                    // Check if opponent is in check
                    if (result.isOpponentInCheck()) {
                        System.out.println("\n*** CHECK! *** " + remoteName + "'s king is under attack!");
                    }

                    currentColor = toggleColor(currentColor);
                } else {
                    continue;
                }
            }
        }

        System.out.println("\n=== Move History ===");
        board.displayMoveHistory();
        board.saveHistoryToFile(localName, remoteName);
        try { socket.close(); } catch (IOException e) { }
    }

    private void listenForMessages() {
        while (running) {
            try {
                String line = in.readLine();
                if (line == null) {
                    if (isHost) {
                        System.out.println("[Network] Opponent disconnected.");
                    } else {
                        System.out.println("[Network] Host disconnected.");
                    }
                    running = false;
                    break;
                }
                if (line.equalsIgnoreCase("QUIT")) {
                    System.out.println("Opponent ended the game.");
                    running = false;
                    break;
                } else if (line.startsWith("WINNER ")) {
                    String winner = line.substring(7);
                    synchronized (board) {
                        board.displayBoard();
                    }
                    System.out.println("\n*** CHECKMATE! ***");
                    System.out.println(winner + " wins by capturing the king!");
                    running = false;
                    break;
                } else if (line.startsWith("MOVE ")) {
                    String mv = line.substring(5);
                    MoveResult result = processMove(mv, remoteColor);
                    if (result != null && result.isSuccess()) {
                        System.out.println("Opponent moved: " + mv);
                        moveCount.incrementAndGet();
                        if (result.isKingCaptured()) {
                            synchronized (board) {
                                board.displayBoard();
                            }
                            System.out.println("\n*** CHECKMATE! ***");
                            System.out.println(remoteName + " (" + remoteColor + ") wins by capturing the king!");
                            running = false;
                            break;
                        }
                        if (result.isOpponentInCheck()) {
                            System.out.println("\n*** CHECK! *** Your king is under attack!");
                        }
                        currentColor = toggleColor(currentColor);
                    } else {
                        System.out.println("Received invalid move from opponent: " + mv);
                    }
                } else if (line.startsWith("CHAT ")) {
                    String chatMessage = line.substring(5);
                    System.out.println("\n[Chat] " + remoteName + ": " + chatMessage);
                    System.out.println();
                } else {
                    System.out.println("Unknown message from opponent: " + line);
                }
            } catch (IOException e) {
                if (running) {
                    System.out.println("[Network] Connection lost: " + e.getMessage());
                    if (isHost) System.out.println("[Network] Opponent connection dropped.");
                    else System.out.println("[Network] Host connection dropped.");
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

                MoveResult result = board.movePiece(fromRow, fromCol, toRow, toCol, playerColor);
                if (result.isSuccess()) {
                    System.out.println("Move applied: " + input);
                }
                return result;
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter format: fromRow fromCol toRow toCol (e.g., 1 a 3 a)");
                return null;
            }
        }
    }

    private int convertLetterToCol(String letter) {
        if (letter.length() != 1) return -1;
        char c = letter.toLowerCase().charAt(0);
        if (c >= 'a' && c <= 'h') return c - 'a';
        return -1;
    }

    private String toggleColor(String color) {
        return color.equals("White") ? "Black" : "White";
    }
}
