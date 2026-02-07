package com.bopersonal.ainchess;

import java.net.Socket;
import java.util.InputMismatchException;
import java.util.Scanner;

import com.bopersonal.AI;
import com.bopersonal.ChessGame;
import com.bopersonal.ChessGameAI;
import com.bopersonal.ChessGameNNAI;
import com.bopersonal.NetworkClient;
import com.bopersonal.NetworkServer;
import com.bopersonal.NetworkedChessGame;
import com.bopersonal.NeuralNetworkAI;
import com.bopersonal.Player;

public class ainchess {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Welcome to the Chess Game!");
        System.out.println("Select opponent: 1. Human 2. AI 3. Neural Network AI 4. Host Network Game 5. Join Network Game");
        int opponent = 0;
        while (true) {
            try {
                opponent = scanner.nextInt();
                break; // Exit loop if input is valid
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter 1, 2, or 3.");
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
}
