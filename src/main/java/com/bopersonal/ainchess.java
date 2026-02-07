package com.bopersonal;

import java.net.Socket;
import java.util.InputMismatchException;
import java.util.Scanner;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class ainchess {
    public static void main(String[] args) {
        // Parse command-line arguments
        boolean useGUI = false;
        if (args.length > 0) {
            String mode = args[0].toLowerCase();
            if (mode.equals("--gui") || mode.equals("gui")) {
                useGUI = true;
            } else if (mode.equals("--cli") || mode.equals("cli")) {
                useGUI = false;
            } else {
                System.out.println("Usage: java com.bopersonal.ainchess [--cli|--gui]");
                System.out.println("  --cli  Launch in command-line mode (default)");
                System.out.println("  --gui  Launch in graphical mode");
                return;
            }
        }
        
        if (useGUI) {
            launchGUIMode();
        } else {
            launchCLIMode();
        }
    }
    
    private static void launchCLIMode() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Welcome to the Chess Game!");
        System.out.println("Select mode:");
        System.out.println("  1. Human vs Human");
        System.out.println("  2. Human vs AI");
        System.out.println("  3. Human vs Neural Network AI");
        System.out.println("  4. Host Network Game");
        System.out.println("  5. Join Network Game");
        int opponent = 0;
        while (true) {
            try {
                opponent = scanner.nextInt();
                break; // Exit loop if input is valid
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter 1-5.");
                scanner.next(); // Clear the invalid input
            }
        }

        if (opponent == 1) {
            System.out.println("You are playing against a human opponent.");
            System.out.print("Enter Player 1 name: ");
            scanner.nextLine(); // Consume the newline after the number
            String player1Name = scanner.nextLine();
            System.out.print("Enter Player 2 name: ");
            String player2Name = scanner.nextLine();
            
            Player player1 = new Player(player1Name, false);
            Player player2 = new Player(player2Name, false);
            ChessGame game = new ChessGame(player1, player2);
            game.startGame();
        } else if (opponent == 2) {
            System.out.println("You are playing against an AI opponent.");
            System.out.print("Enter your name: ");
            scanner.nextLine(); // Consume the newline after the number
            String playerName = scanner.nextLine();
            
            Player humanPlayer = new Player(playerName, false);
            Player aiPlayerObj = new Player("Chess AI", true);
            AI ai = new AI("Black");
            ChessGameAI game = new ChessGameAI(humanPlayer, aiPlayerObj, ai);
            game.startGame();
        } else if (opponent == 3) {
            System.out.println("You are playing against a Neural Network AI opponent.");
            System.out.print("Enter your name: ");
            scanner.nextLine(); // Consume the newline after the number
            String playerName = scanner.nextLine();
            
            Player humanPlayer = new Player(playerName, false);
            Player aiPlayerObj = new Player("Neural Network AI", true);
            NeuralNetworkAI nnAI = new NeuralNetworkAI("Black");
            ChessGameNNAI game = new ChessGameNNAI(humanPlayer, aiPlayerObj, nnAI);
            game.startGame();
        }

        // Network options
        if (opponent == 4) {
            // Host a network game
            try {
                scanner.nextLine(); // consume newline
                System.out.print("Enter your name: ");
                String name = scanner.nextLine();
                System.out.print("Enter port to host on (default 5000): ");
                String portStr = scanner.nextLine().trim();
                int port = portStr.isEmpty() ? 5000 : Integer.parseInt(portStr);

                NetworkServer server = new NetworkServer(port);
                Socket clientSock = server.accept();
                NetworkedChessGame netGame = new NetworkedChessGame(clientSock, true, name);
                netGame.start();
                server.close();
            } catch (Exception e) {
                System.out.println("Network error: " + e.getMessage());
            }
        } else if (opponent == 5) {
            // Join a network game
            try {
                scanner.nextLine(); // consume newline
                System.out.print("Enter your name: ");
                String name = scanner.nextLine();
                System.out.print("Enter host address: ");
                String host = scanner.nextLine();
                System.out.print("Enter port (default 5000): ");
                String portStr = scanner.nextLine().trim();
                int port = portStr.isEmpty() ? 5000 : Integer.parseInt(portStr);

                Socket sock = NetworkClient.connect(host, port);
                NetworkedChessGame netGame = new NetworkedChessGame(sock, false, name);
                netGame.start();
            } catch (Exception e) {
                System.out.println("Network error: " + e.getMessage());
            }
        }

        // If selection wasn't 1-5, inform the user
        if (opponent < 1 || opponent > 5) {
            System.out.println("Invalid selection. Please restart the game.");
        }

        scanner.close();
    }
    
    private static void launchGUIMode() {
        SwingUtilities.invokeLater(() -> {
            String[] options = {
                "Human vs Human",
                "Human vs AI",
                "Human vs Neural Network AI",
                "Host Network Game",
                "Join Network Game"
            };
            
            String choice = (String) JOptionPane.showInputDialog(
                null,
                "Welcome to Chess Game!\n\nSelect game mode:",
                "Chess Game",
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
            );
            
            if (choice == null) {
                System.exit(0);
                return;
            }
            
            int modeIndex = -1;
            for (int i = 0; i < options.length; i++) {
                if (options[i].equals(choice)) {
                    modeIndex = i + 1;
                    break;
                }
            }
            
            switch (modeIndex) {
                case 1: // Human vs Human
                    launchGUIHumanVsHuman();
                    break;
                case 2: // Human vs AI
                    JOptionPane.showMessageDialog(null, 
                        "AI mode is currently only available in CLI mode.\nPlease restart with: java com.bopersonal.ainchess --cli",
                        "Not Available", JOptionPane.INFORMATION_MESSAGE);
                    break;
                case 3: // Neural Network AI
                    JOptionPane.showMessageDialog(null, 
                        "Neural Network AI mode is currently only available in CLI mode.\nPlease restart with: java com.bopersonal.ainchess --cli",
                        "Not Available", JOptionPane.INFORMATION_MESSAGE);
                    break;
                case 4: // Host Network
                    JOptionPane.showMessageDialog(null, 
                        "Network mode is currently only available in CLI mode.\nPlease restart with: java com.bopersonal.ainchess --cli",
                        "Not Available", JOptionPane.INFORMATION_MESSAGE);
                    break;
                case 5: // Join Network
                    JOptionPane.showMessageDialog(null, 
                        "Network mode is currently only available in CLI mode.\nPlease restart with: java com.bopersonal.ainchess --cli",
                        "Not Available", JOptionPane.INFORMATION_MESSAGE);
                    break;
            }
        });
    }
    
    private static void launchGUIHumanVsHuman() {
        String player1Name = JOptionPane.showInputDialog(null, "Enter Player 1 name:", "Player 1", JOptionPane.QUESTION_MESSAGE);
        if (player1Name == null || player1Name.trim().isEmpty()) {
            player1Name = "Player 1";
        }
        
        String player2Name = JOptionPane.showInputDialog(null, "Enter Player 2 name:", "Player 2", JOptionPane.QUESTION_MESSAGE);
        if (player2Name == null || player2Name.trim().isEmpty()) {
            player2Name = "Player 2";
        }
        
        Player player1 = new Player(player1Name, false);
        Player player2 = new Player(player2Name, false);
        ChessGameGUI game = new ChessGameGUI(player1, player2);
        game.startGame();
    }
}
