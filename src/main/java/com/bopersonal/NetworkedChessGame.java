package com.bopersonal;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class NetworkedChessGame {
    private GameSession session;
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
    private volatile boolean disconnected;

    public NetworkedChessGame(Socket socket, boolean isHost, String localName) throws IOException {
        this.socket = socket;
        this.isHost = isHost;
        this.localName = localName;
        this.scanner = new Scanner(System.in);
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
        
        // Create shared game session with both player names
        this.session = new GameSession(isHost ? localName : remoteName, isHost ? remoteName : localName);
    }

    public void start() {
        System.out.println("\n=== Network Chess Game Started ===");
        System.out.println(localName + " (" + localColor + ") vs " + remoteName + " (" + remoteColor + ")");
        System.out.println("Use coordinates 1-8 for rows and a-h for columns.");
        running = true;
        disconnected = false;

        Thread listenerThread = new Thread(this::listenForMessages, "NetworkListener");
        listenerThread.setDaemon(true);
        listenerThread.start();

        while (running) {
            synchronized (session.getBoard()) {
                session.getBoard().displayBoard();
            }

            boolean localTurn = session.getCurrentColor().equals(localColor);
            if (localTurn) {
                System.out.println(localName + "'s turn (" + localColor + ") - Move #" + (session.getMoveCount() + 1));
                System.out.println("Enter move (format: fromRow fromCol toRow toCol), 'undo', 'restart', /message, 'history', or 'quit':");
            } else {
                System.out.println("Waiting for opponent's move... You can type /message, 'history', or 'quit':");
            }

            String input;
            try {
                input = scanner.nextLine().trim();
            } catch (IllegalStateException e) {
                // Scanner was closed (likely due to disconnection detected by listener thread)
                if (!running) {
                    break;
                }
                throw e;
            }
            if (!running) {
                break;
            }

            if (input.equalsIgnoreCase("quit")) {
                out.println("QUIT");
                if (out.checkError()) {
                    System.out.println("[Network] Unable to send quit to opponent — connection may be lost.");
                }
                System.out.println("You ended the game.");
                session.getBoard().saveHistoryToFile(localName, remoteName);
                running = false;
                break;
            } else if (input.equalsIgnoreCase("history")) {
                session.getBoard().displayMoveHistory();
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
            } else if (!session.getCurrentColor().equals(localColor)) {
                // Check current turn status (may have changed due to listener thread)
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

                    // Check if king was captured (game over)
                    if (result.isKingCaptured()) {
                        session.getBoard().displayBoard();
                        System.out.println("\n*** CHECKMATE! ***");
                        System.out.println(localName + " (" + localColor + ") wins by capturing the king!");
                        out.println("WINNER " + localName);
                        session.getBoard().displayMoveHistory();
                        session.getBoard().saveHistoryToFile(localName, remoteName);
                        running = false;
                        break;
                    }

                    // Check if opponent is in check
                    if (result.isOpponentInCheck()) {
                        System.out.println("\n*** CHECK! *** " + remoteName + "'s king is under attack!");
                    }
                } else {
                    continue;
                }
            }
        }

        if (disconnected) {
            return;
        }

        System.out.println("\n=== Move History ===");
        session.getBoard().displayMoveHistory();
        session.getBoard().saveHistoryToFile(localName, remoteName);
        try { socket.close(); } catch (IOException e) { }
    }

    private void listenForMessages() {
        while (running) {
            try {
                String line = in.readLine();
                if (line == null) {
                    if (isHost) {
                        handleDisconnect("[Network] Opponent disconnected.");
                    } else {
                        handleDisconnect("[Network] Host disconnected.");
                    }
                    break;
                }
                if (line.equalsIgnoreCase("QUIT")) {
                    System.out.println("Opponent ended the game.");
                    running = false;
                    break;
                } else if (line.startsWith("WINNER ")) {
                    String winner = line.substring(7);
                    session.getBoard().displayBoard();
                    System.out.println("\n*** CHECKMATE! ***");
                    System.out.println(winner + " wins by capturing the king!");
                    running = false;
                    break;
                } else if (line.startsWith("MOVE ")) {
                    String mv = line.substring(5);
                    MoveResult result = processMove(mv, remoteColor);
                    if (result != null && result.isSuccess()) {
                        System.out.println("Opponent moved: " + mv);
                        session.getBoard().displayBoard();
                        
                        if (result.isKingCaptured()) {
                            System.out.println("\n*** CHECKMATE! ***");
                            System.out.println(remoteName + " (" + remoteColor + ") wins by capturing the king!");
                            running = false;
                            break;
                        }
                        if (result.isOpponentInCheck()) {
                            System.out.println("\n*** CHECK! *** Your king is under attack!");
                        }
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
                    String message = "[Network] Connection lost: " + e.getMessage();
                    if (isHost) {
                        handleDisconnect(message + "\n[Network] Opponent connection dropped.");
                    } else {
                        handleDisconnect(message + "\n[Network] Host connection dropped.");
                    }
                } else {
                    running = false;
                }
                break;
            }
        }
    }

    private void handleDisconnect(String message) {
        System.out.println(message);
        disconnected = true;
        running = false;
        try { socket.close(); } catch (IOException e) { }
        // Close scanner to interrupt main thread's input waiting
        try { scanner.close(); } catch (IllegalStateException e) { }
    }

    private MoveResult processMove(String input, String playerColor) {
        // Delegate to GameSession for unified move validation and execution
        MoveResult result = session.processMove(input, playerColor);
        if (result != null && result.isSuccess()) {
            System.out.println("Move applied: " + input);
        } else if (result != null) {
            System.out.println("Invalid format. Please use: fromRow fromCol toRow toCol (e.g., 1 a 3 a)");
        }
        return result;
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
