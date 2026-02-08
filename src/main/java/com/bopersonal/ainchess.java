package com.bopersonal;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.io.IOException;
import java.net.Socket;
import java.util.InputMismatchException;
import java.util.Scanner;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class ainchess {
    private static GameConfig lastConfig;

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
        System.out.println("  4. Human vs Stockfish");
        System.out.println("  5. Host Network Game");
        System.out.println("  6. Join Network Game");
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
            Difficulty difficulty = promptDifficultyCLI(scanner);
            
            Player humanPlayer = new Player(playerName, false);
            Player aiPlayerObj = new Player("Chess AI", true);
            AI ai = new AI("Black", difficulty);
            ChessGameAI game = new ChessGameAI(humanPlayer, aiPlayerObj, ai);
            game.startGame();
        } else if (opponent == 3) {
            System.out.println("You are playing against a Neural Network AI opponent.");
            System.out.print("Enter your name: ");
            scanner.nextLine(); // Consume the newline after the number
            String playerName = scanner.nextLine();
            Difficulty difficulty = promptDifficultyCLI(scanner);
            
            Player humanPlayer = new Player(playerName, false);
            Player aiPlayerObj = new Player("Neural Network AI", true);
            NeuralNetworkAI nnAI = new NeuralNetworkAI("Black", difficulty);
            ChessGameNNAI game = new ChessGameNNAI(humanPlayer, aiPlayerObj, nnAI);
            game.startGame();
        } else if (opponent == 4) {
            System.out.println("You are playing against Stockfish.");
            System.out.print("Enter your name: ");
            scanner.nextLine(); // Consume the newline after the number
            String playerName = scanner.nextLine();
            Difficulty difficulty = promptStockfishLevelCLI(scanner);

            Player humanPlayer = new Player(playerName, false);
            Player stockfishPlayer = new Player("Stockfish", true);
            try {
                ChessGameStockfish game = new ChessGameStockfish(humanPlayer, stockfishPlayer, difficulty);
                game.startGame();
            } catch (IOException e) {
                System.out.println("Stockfish error: " + e.getMessage());
            }
        }

        // Network options
        if (opponent == 5) {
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
        } else if (opponent == 6) {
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
        if (opponent < 1 || opponent > 6) {
            System.out.println("Invalid selection. Please restart the game.");
        }

        scanner.close();
    }
    
    private static void launchGUIMode() {
        SwingUtilities.invokeLater(() -> {
            GameConfig config = showUnifiedConfigDialog();
            if (config == null) {
                System.exit(0);
                return;
            }

            switch (config.mode) {
                case HUMAN_VS_HUMAN:
                    Player player1 = new Player(config.player1Name, false);
                    Player player2 = new Player(config.player2Name, false);
                    ChessGameGUI game = new ChessGameGUI(player1, player2);
                    if (config.timeControl != TimeControl.UNLIMITED) {
                        game.setTimer(new GameTimer(config.timeControl.getTimeMs()));
                    }
                    game.startGame();
                    break;
                case HUMAN_VS_AI:
                    Player humanPlayer = new Player(config.playerName, false);
                    Player aiPlayerObj = new Player("Chess AI", true);
                    AI ai = new AI("Black", config.difficulty);
                    ChessGameGUIAI aiGame = new ChessGameGUIAI(humanPlayer, aiPlayerObj, ai);
                    if (config.timeControl != TimeControl.UNLIMITED) {
                        aiGame.setTimer(new GameTimer(config.timeControl.getTimeMs()));
                    }
                    aiGame.startGame();
                    break;
                case HUMAN_VS_NNAI:
                    Player nnHumanPlayer = new Player(config.playerName, false);
                    Player nnAiPlayerObj = new Player("Neural Network AI", true);
                    NeuralNetworkAI nnAI = new NeuralNetworkAI("Black", config.difficulty);
                    ChessGameGUIAI nnGame = new ChessGameGUIAI(nnHumanPlayer, nnAiPlayerObj, nnAI);
                    if (config.timeControl != TimeControl.UNLIMITED) {
                        nnGame.setTimer(new GameTimer(config.timeControl.getTimeMs()));
                    }
                    nnGame.startGame();
                    break;
                case HUMAN_VS_STOCKFISH:
                    try {
                        Player stockfishHuman = new Player(config.playerName, false);
                        Player stockfishPlayer = new Player("Stockfish", true);
                        ChessGameGUIStockfish stockfishGame = new ChessGameGUIStockfish(stockfishHuman, stockfishPlayer, config.difficulty);
                        if (config.timeControl != TimeControl.UNLIMITED) {
                            stockfishGame.setTimer(new GameTimer(config.timeControl.getTimeMs()));
                        }
                        stockfishGame.startGame();
                    } catch (IOException e) {
                        JOptionPane.showMessageDialog(null, "Stockfish error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                    break;
                case HOST_NETWORK:
                    launchGUIHostNetwork(config.playerName, config.port);
                    break;
                case JOIN_NETWORK:
                    launchGUIJoinNetwork(config.playerName, config.host, config.port);
                    break;
            }
        });
    }
    
    private static Difficulty promptDifficultyCLI(Scanner scanner) {
        System.out.println("Select AI difficulty:");
        System.out.println("  1. Easy");
        System.out.println("  2. Medium");
        System.out.println("  3. Hard");
        while (true) {
            try {
                int choice = scanner.nextInt();
                scanner.nextLine(); // Consume trailing newline
                if (choice == 1) return Difficulty.EASY;
                if (choice == 2) return Difficulty.MEDIUM;
                if (choice == 3) return Difficulty.HARD;
            } catch (InputMismatchException e) {
                scanner.next(); // Clear invalid input
            }
            System.out.println("Invalid input. Please enter 1-3.");
        }
    }

    private static Difficulty promptStockfishLevelCLI(Scanner scanner) {
        System.out.println("Select Stockfish level:");
        System.out.println("  1. Level 1 - Novice");
        System.out.println("  2. Level 2 - Beginner");
        System.out.println("  3. Level 3 - Intermediate");
        System.out.println("  4. Level 4 - Advanced");
        System.out.println("  5. Level 5 - Expert");
        System.out.println("  6. Level 6 - Master");
        System.out.println("  7. Level 7 - Grandmaster");
        System.out.println("  8. Level 8 - Superhuman");
        while (true) {
            try {
                int choice = scanner.nextInt();
                scanner.nextLine(); // Consume trailing newline
                switch (choice) {
                    case 1:
                        return Difficulty.STOCKFISH_LEVEL_1;
                    case 2:
                        return Difficulty.STOCKFISH_LEVEL_2;
                    case 3:
                        return Difficulty.STOCKFISH_LEVEL_3;
                    case 4:
                        return Difficulty.STOCKFISH_LEVEL_4;
                    case 5:
                        return Difficulty.STOCKFISH_LEVEL_5;
                    case 6:
                        return Difficulty.STOCKFISH_LEVEL_6;
                    case 7:
                        return Difficulty.STOCKFISH_LEVEL_7;
                    case 8:
                        return Difficulty.STOCKFISH_LEVEL_8;
                    default:
                        break;
                }
            } catch (InputMismatchException e) {
                scanner.next(); // Clear invalid input
            }
            System.out.println("Invalid input. Please enter 1-8.");
        }
    }

    private static Difficulty promptDifficultyGUI() {
        String[] options = {"Easy", "Medium", "Hard"};
        String choice = (String) JOptionPane.showInputDialog(
            null,
            "Select AI difficulty:",
            "Difficulty",
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[1]
        );

        if (choice == null) {
            return null;
        }

        switch (choice) {
            case "Easy":
                return Difficulty.EASY;
            case "Medium":
                return Difficulty.MEDIUM;
            case "Hard":
                return Difficulty.HARD;
            default:
                return Difficulty.MEDIUM;
        }
    }

    private static Difficulty promptStockfishLevelGUI() {
        String[] options = {
            "Level 1 - Novice",
            "Level 2 - Beginner",
            "Level 3 - Intermediate",
            "Level 4 - Advanced",
            "Level 5 - Expert",
            "Level 6 - Master",
            "Level 7 - Grandmaster",
            "Level 8 - Superhuman"
        };
        String choice = (String) JOptionPane.showInputDialog(
            null,
            "Select Stockfish level:",
            "Stockfish Level",
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[4]
        );

        if (choice == null) {
            return null;
        }

        switch (choice) {
            case "Level 1 - Novice":
                return Difficulty.STOCKFISH_LEVEL_1;
            case "Level 2 - Beginner":
                return Difficulty.STOCKFISH_LEVEL_2;
            case "Level 3 - Intermediate":
                return Difficulty.STOCKFISH_LEVEL_3;
            case "Level 4 - Advanced":
                return Difficulty.STOCKFISH_LEVEL_4;
            case "Level 5 - Expert":
                return Difficulty.STOCKFISH_LEVEL_5;
            case "Level 6 - Master":
                return Difficulty.STOCKFISH_LEVEL_6;
            case "Level 7 - Grandmaster":
                return Difficulty.STOCKFISH_LEVEL_7;
            case "Level 8 - Superhuman":
                return Difficulty.STOCKFISH_LEVEL_8;
            default:
                return Difficulty.STOCKFISH_LEVEL_5;
        }
    }

    private static TimeControl promptTimeControlGUI() {
        TimeControl[] options = {
            TimeControl.UNLIMITED,
            TimeControl.BULLET_1,
            TimeControl.BULLET_3,
            TimeControl.BLITZ_5,
            TimeControl.BLITZ_10,
            TimeControl.RAPID_15,
            TimeControl.RAPID_25,
            TimeControl.CLASSICAL_30,
            TimeControl.CLASSICAL_60,
            TimeControl.CLASSICAL_180
        };

        TimeControl choice = (TimeControl) JOptionPane.showInputDialog(
            null,
            "Select time control per player:",
            "Time Control",
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            TimeControl.UNLIMITED
        );

        return choice;
    }
    
    private static void launchGUIHostNetwork() {
        launchGUIHostNetwork("Host", 5000);
    }
    
    private static void launchGUIJoinNetwork() {
        launchGUIJoinNetwork("Player", "localhost", 5000);
    }

    private static void launchGUIHostNetwork(String name, int port) {
        try {
            JOptionPane.showMessageDialog(null, "Waiting for opponent to connect on port " + port + "...", "Waiting", JOptionPane.INFORMATION_MESSAGE);
            NetworkServer server = new NetworkServer(port);
            Socket clientSock = server.accept();
            NetworkedChessGameGUI netGame = new NetworkedChessGameGUI(clientSock, true, name);
            netGame.start();
            server.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Network error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void launchGUIJoinNetwork(String name, String host, int port) {
        try {
            Socket sock = NetworkClient.connect(host, port);
            NetworkedChessGameGUI netGame = new NetworkedChessGameGUI(sock, false, name);
            netGame.start();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Network error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private enum GameMode {
        HUMAN_VS_HUMAN,
        HUMAN_VS_AI,
        HUMAN_VS_NNAI,
        HUMAN_VS_STOCKFISH,
        HOST_NETWORK,
        JOIN_NETWORK
    }

    private static class GameConfig {
        private final GameMode mode;
        private String player1Name;
        private String player2Name;
        private String playerName;
        private Difficulty difficulty;
        private TimeControl timeControl;
        private String host;
        private int port;

        private GameConfig(GameMode mode) {
            this.mode = mode;
        }
    }

    private static GameConfig showUnifiedConfigDialog() {
        JDialog dialog = new JDialog((java.awt.Frame) null, "Chess Game Setup", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setLayout(new BorderLayout(10, 10));

        String[] modeOptions = {
            "Human vs Human",
            "Human vs AI",
            "Human vs Neural Network AI",
            "Human vs Stockfish",
            "Host Network Game",
            "Join Network Game"
        };

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        topPanel.add(new JLabel("Game Mode:"), BorderLayout.WEST);
        JComboBox<String> modeCombo = new JComboBox<>(modeOptions);
        topPanel.add(modeCombo, BorderLayout.CENTER);
        dialog.add(topPanel, BorderLayout.NORTH);

        JPanel cards = new JPanel(new CardLayout());
        cards.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Human vs Human panel
        JTextField hvhPlayer1 = new JTextField("Player 1");
        JTextField hvhPlayer2 = new JTextField("Player 2");
        JComboBox<TimeControl> hvhTime = new JComboBox<>(timeControlOptions());
        hvhTime.setSelectedItem(TimeControl.BLITZ_5);
        cards.add(buildPanel(new String[] {"Player 1", "Player 2", "Time Control"}, new javax.swing.JComponent[] {hvhPlayer1, hvhPlayer2, hvhTime}), GameMode.HUMAN_VS_HUMAN.name());

        // Human vs AI panel
        JTextField aiPlayer = new JTextField("Player");
        JComboBox<Difficulty> aiDifficulty = new JComboBox<>(new Difficulty[] {Difficulty.EASY, Difficulty.MEDIUM, Difficulty.HARD});
        aiDifficulty.setSelectedItem(Difficulty.MEDIUM);
        JComboBox<TimeControl> aiTime = new JComboBox<>(timeControlOptions());
        aiTime.setSelectedItem(TimeControl.BLITZ_5);
        cards.add(buildPanel(new String[] {"Player", "AI Difficulty", "Time Control"}, new javax.swing.JComponent[] {aiPlayer, aiDifficulty, aiTime}), GameMode.HUMAN_VS_AI.name());

        // Human vs NNAI panel
        JTextField nnPlayer = new JTextField("Player");
        JComboBox<Difficulty> nnDifficulty = new JComboBox<>(new Difficulty[] {Difficulty.EASY, Difficulty.MEDIUM, Difficulty.HARD});
        nnDifficulty.setSelectedItem(Difficulty.MEDIUM);
        JComboBox<TimeControl> nnTime = new JComboBox<>(timeControlOptions());
        nnTime.setSelectedItem(TimeControl.BLITZ_5);
        cards.add(buildPanel(new String[] {"Player", "NN AI Difficulty", "Time Control"}, new javax.swing.JComponent[] {nnPlayer, nnDifficulty, nnTime}), GameMode.HUMAN_VS_NNAI.name());

        // Human vs Stockfish panel
        JTextField stockfishPlayer = new JTextField("Player");
        JComboBox<Difficulty> stockfishLevel = new JComboBox<>(new Difficulty[] {
            Difficulty.STOCKFISH_LEVEL_1,
            Difficulty.STOCKFISH_LEVEL_2,
            Difficulty.STOCKFISH_LEVEL_3,
            Difficulty.STOCKFISH_LEVEL_4,
            Difficulty.STOCKFISH_LEVEL_5,
            Difficulty.STOCKFISH_LEVEL_6,
            Difficulty.STOCKFISH_LEVEL_7,
            Difficulty.STOCKFISH_LEVEL_8
        });
        stockfishLevel.setSelectedItem(Difficulty.STOCKFISH_LEVEL_5);
        JComboBox<TimeControl> stockfishTime = new JComboBox<>(timeControlOptions());
        stockfishTime.setSelectedItem(TimeControl.BLITZ_5);
        cards.add(buildPanel(new String[] {"Player", "Stockfish Level", "Time Control"}, new javax.swing.JComponent[] {stockfishPlayer, stockfishLevel, stockfishTime}), GameMode.HUMAN_VS_STOCKFISH.name());

        // Host Network panel
        JTextField hostName = new JTextField("Host");
        JTextField hostPort = new JTextField("5000");
        cards.add(buildPanel(new String[] {"Name", "Port"}, new javax.swing.JComponent[] {hostName, hostPort}), GameMode.HOST_NETWORK.name());

        // Join Network panel
        JTextField joinName = new JTextField("Player");
        JTextField joinHost = new JTextField("localhost");
        JTextField joinPort = new JTextField("5000");
        cards.add(buildPanel(new String[] {"Name", "Host", "Port"}, new javax.swing.JComponent[] {joinName, joinHost, joinPort}), GameMode.JOIN_NETWORK.name());

        dialog.add(cards, BorderLayout.CENTER);

        JLabel errorLabel = new JLabel(" ");
        errorLabel.setForeground(new Color(180, 0, 0));
        errorLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        JCheckBox rememberBox = new JCheckBox("Remember last settings");
        rememberBox.setSelected(lastConfig != null);

        JPanel buttonPanel = new JPanel();
        JButton cancelButton = new JButton("Cancel");
        JButton startButton = new JButton("Start");
        buttonPanel.add(cancelButton);
        buttonPanel.add(startButton);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(errorLabel, BorderLayout.CENTER);
        bottomPanel.add(rememberBox, BorderLayout.NORTH);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);
        dialog.add(bottomPanel, BorderLayout.SOUTH);

        CardLayout cardLayout = (CardLayout) cards.getLayout();
        cardLayout.show(cards, GameMode.HUMAN_VS_HUMAN.name());

        modeCombo.addActionListener(e -> {
            GameMode mode = modeFromSelection((String) modeCombo.getSelectedItem());
            cardLayout.show(cards, mode.name());
            errorLabel.setText(" ");
        });

        final GameConfig[] result = new GameConfig[1];

        if (lastConfig != null) {
            applyLastConfig(lastConfig, modeCombo, cardLayout, cards,
                hvhPlayer1, hvhPlayer2, hvhTime,
                aiPlayer, aiDifficulty, aiTime,
                nnPlayer, nnDifficulty, nnTime,
                stockfishPlayer, stockfishLevel, stockfishTime,
                hostName, hostPort,
                joinName, joinHost, joinPort);
        }

        cancelButton.addActionListener(e -> dialog.dispose());
        startButton.addActionListener(e -> {
            GameMode mode = modeFromSelection((String) modeCombo.getSelectedItem());
            GameConfig config = new GameConfig(mode);

            if (mode == GameMode.HUMAN_VS_HUMAN) {
                config.player1Name = hvhPlayer1.getText().trim();
                config.player2Name = hvhPlayer2.getText().trim();
                config.timeControl = (TimeControl) hvhTime.getSelectedItem();
                if (config.player1Name.isEmpty() || config.player2Name.isEmpty()) {
                    errorLabel.setText("Please enter both player names.");
                    return;
                }
            } else if (mode == GameMode.HUMAN_VS_AI) {
                config.playerName = aiPlayer.getText().trim();
                config.difficulty = (Difficulty) aiDifficulty.getSelectedItem();
                config.timeControl = (TimeControl) aiTime.getSelectedItem();
                if (config.playerName.isEmpty()) {
                    errorLabel.setText("Please enter your name.");
                    return;
                }
            } else if (mode == GameMode.HUMAN_VS_NNAI) {
                config.playerName = nnPlayer.getText().trim();
                config.difficulty = (Difficulty) nnDifficulty.getSelectedItem();
                config.timeControl = (TimeControl) nnTime.getSelectedItem();
                if (config.playerName.isEmpty()) {
                    errorLabel.setText("Please enter your name.");
                    return;
                }
            } else if (mode == GameMode.HUMAN_VS_STOCKFISH) {
                config.playerName = stockfishPlayer.getText().trim();
                config.difficulty = (Difficulty) stockfishLevel.getSelectedItem();
                config.timeControl = (TimeControl) stockfishTime.getSelectedItem();
                if (config.playerName.isEmpty()) {
                    errorLabel.setText("Please enter your name.");
                    return;
                }
            } else if (mode == GameMode.HOST_NETWORK) {
                config.playerName = hostName.getText().trim();
                String portValue = hostPort.getText().trim();
                if (config.playerName.isEmpty()) {
                    errorLabel.setText("Please enter your name.");
                    return;
                }
                Integer port = parsePort(portValue, errorLabel);
                if (port == null) {
                    return;
                }
                config.port = port;
            } else if (mode == GameMode.JOIN_NETWORK) {
                config.playerName = joinName.getText().trim();
                config.host = joinHost.getText().trim();
                String portValue = joinPort.getText().trim();
                if (config.playerName.isEmpty()) {
                    errorLabel.setText("Please enter your name.");
                    return;
                }
                if (config.host.isEmpty()) {
                    errorLabel.setText("Please enter host address.");
                    return;
                }
                Integer port = parsePort(portValue, errorLabel);
                if (port == null) {
                    return;
                }
                config.port = port;
            }

            if (rememberBox.isSelected()) {
                lastConfig = config;
            } else {
                lastConfig = null;
            }
            result[0] = config;
            dialog.dispose();
        });

        dialog.setPreferredSize(new Dimension(520, 360));
        dialog.pack();
        dialog.setLocationRelativeTo(null);
        dialog.setVisible(true);

        return result[0];
    }

    private static void applyLastConfig(
        GameConfig config,
        JComboBox<String> modeCombo,
        CardLayout cardLayout,
        JPanel cards,
        JTextField hvhPlayer1,
        JTextField hvhPlayer2,
        JComboBox<TimeControl> hvhTime,
        JTextField aiPlayer,
        JComboBox<Difficulty> aiDifficulty,
        JComboBox<TimeControl> aiTime,
        JTextField nnPlayer,
        JComboBox<Difficulty> nnDifficulty,
        JComboBox<TimeControl> nnTime,
        JTextField stockfishPlayer,
        JComboBox<Difficulty> stockfishLevel,
        JComboBox<TimeControl> stockfishTime,
        JTextField hostName,
        JTextField hostPort,
        JTextField joinName,
        JTextField joinHost,
        JTextField joinPort
    ) {
        if (config == null) {
            return;
        }

        switch (config.mode) {
            case HUMAN_VS_AI:
                modeCombo.setSelectedItem("Human vs AI");
                break;
            case HUMAN_VS_NNAI:
                modeCombo.setSelectedItem("Human vs Neural Network AI");
                break;
            case HUMAN_VS_STOCKFISH:
                modeCombo.setSelectedItem("Human vs Stockfish");
                break;
            case HOST_NETWORK:
                modeCombo.setSelectedItem("Host Network Game");
                break;
            case JOIN_NETWORK:
                modeCombo.setSelectedItem("Join Network Game");
                break;
            case HUMAN_VS_HUMAN:
            default:
                modeCombo.setSelectedItem("Human vs Human");
                break;
        }

        cardLayout.show(cards, config.mode.name());

        if (config.player1Name != null) {
            hvhPlayer1.setText(config.player1Name);
        }
        if (config.player2Name != null) {
            hvhPlayer2.setText(config.player2Name);
        }
        if (config.timeControl != null) {
            hvhTime.setSelectedItem(config.timeControl);
        }

        if (config.playerName != null) {
            aiPlayer.setText(config.playerName);
            nnPlayer.setText(config.playerName);
            stockfishPlayer.setText(config.playerName);
            hostName.setText(config.playerName);
            joinName.setText(config.playerName);
        }
        if (config.difficulty != null) {
            aiDifficulty.setSelectedItem(config.difficulty);
            nnDifficulty.setSelectedItem(config.difficulty);
            stockfishLevel.setSelectedItem(config.difficulty);
        }
        if (config.timeControl != null) {
            aiTime.setSelectedItem(config.timeControl);
            nnTime.setSelectedItem(config.timeControl);
            stockfishTime.setSelectedItem(config.timeControl);
        }
        if (config.host != null) {
            joinHost.setText(config.host);
        }
        if (config.port > 0) {
            hostPort.setText(String.valueOf(config.port));
            joinPort.setText(String.valueOf(config.port));
        }
    }

    private static TimeControl[] timeControlOptions() {
        return new TimeControl[] {
            TimeControl.UNLIMITED,
            TimeControl.BULLET_1,
            TimeControl.BULLET_3,
            TimeControl.BLITZ_5,
            TimeControl.BLITZ_10,
            TimeControl.RAPID_15,
            TimeControl.RAPID_25,
            TimeControl.CLASSICAL_30,
            TimeControl.CLASSICAL_60,
            TimeControl.CLASSICAL_180
        };
    }

    private static JPanel buildPanel(String[] labels, javax.swing.JComponent[] fields) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = 0;
        labelConstraints.anchor = GridBagConstraints.WEST;
        labelConstraints.insets = new java.awt.Insets(6, 0, 6, 12);

        GridBagConstraints fieldConstraints = new GridBagConstraints();
        fieldConstraints.gridx = 1;
        fieldConstraints.gridy = 0;
        fieldConstraints.weightx = 1.0;
        fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
        fieldConstraints.anchor = GridBagConstraints.WEST;
        fieldConstraints.insets = new java.awt.Insets(6, 0, 6, 0);

        for (int i = 0; i < labels.length; i++) {
            labelConstraints.gridy = i;
            fieldConstraints.gridy = i;
            panel.add(new JLabel(labels[i] + ":"), labelConstraints);
            panel.add(fields[i], fieldConstraints);
        }

        return panel;
    }

    private static GameMode modeFromSelection(String selection) {
        if ("Human vs AI".equals(selection)) {
            return GameMode.HUMAN_VS_AI;
        }
        if ("Human vs Neural Network AI".equals(selection)) {
            return GameMode.HUMAN_VS_NNAI;
        }
        if ("Human vs Stockfish".equals(selection)) {
            return GameMode.HUMAN_VS_STOCKFISH;
        }
        if ("Host Network Game".equals(selection)) {
            return GameMode.HOST_NETWORK;
        }
        if ("Join Network Game".equals(selection)) {
            return GameMode.JOIN_NETWORK;
        }
        return GameMode.HUMAN_VS_HUMAN;
    }

    private static Integer parsePort(String value, JLabel errorLabel) {
        if (value.isEmpty()) {
            errorLabel.setText("Please enter a port number.");
            return null;
        }
        try {
            int port = Integer.parseInt(value);
            if (port < 1 || port > 65535) {
                errorLabel.setText("Port must be between 1 and 65535.");
                return null;
            }
            return port;
        } catch (NumberFormatException e) {
            errorLabel.setText("Port must be a number.");
            return null;
        }
    }
}
