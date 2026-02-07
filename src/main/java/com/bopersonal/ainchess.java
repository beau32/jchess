package com.bopersonal;

import java.net.Socket;
import java.util.InputMismatchException;
import java.util.Scanner;

public class ainchess {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Welcome to the Chess Game!");
        System.out.println("Select mode:");
        System.out.println("  1. Human vs Human (CLI)");
        System.out.println("  2. Human vs AI (CLI)");
        System.out.println("  3. Human vs Neural Network AI (CLI)");
        System.out.println("  4. Host Network Game (CLI)");
        System.out.println("  5. Join Network Game (CLI)");
        System.out.println("  6. Human vs Human (GUI)");
        int opponent = 0;
        while (true) {
            try {
                opponent = scanner.nextInt();
                break; // Exit loop if input is valid
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter 1-6.");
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
        } else if (opponent == 6) {
            // GUI mode
            System.out.println("Launching GUI Chess Game...");
            scanner.nextLine(); // consume newline
            System.out.print("Enter Player 1 name: ");
            String player1Name = scanner.nextLine();
            System.out.print("Enter Player 2 name: ");
            String player2Name = scanner.nextLine();
            
            Player player1 = new Player(player1Name, false);
            Player player2 = new Player(player2Name, false);
            ChessGameGUI game = new ChessGameGUI(player1, player2);
            game.startGame();
        }

        // If selection wasn't 1-6, inform the user
        if (opponent < 1 || opponent > 6) {
            System.out.println("Invalid selection. Please restart the game.");
        }

        scanner.close();
    }
}
