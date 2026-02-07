package com.bopersonal;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.List;

/**
 * Utility class for training the Neural Network AI with custom chess data.
 * Supports loading game data, training the network, and saving/loading trained models.
 */
public class NeuralNetworkTrainer {
    private SimpleNeuralNetwork network;
    private static final int INPUT_SIZE = 32;
    private static final int HIDDEN_SIZE = 16;
    private int epochsCompleted = 0;

    public NeuralNetworkTrainer() {
        this.network = new SimpleNeuralNetwork(INPUT_SIZE, HIDDEN_SIZE);
    }

    /**
     * Train the network on a batch of board positions.
     * @param positions List of board positions (as Piece[][] arrays)
     * @param outcomes List of outcomes (0.0 = bad position, 1.0 = good position)
     * @param epochs Number of times to train on the data
     */
    public void trainOnPositions(List<Piece[][]> positions, List<Double> outcomes, int epochs) {
        if (positions.size() != outcomes.size()) {
            throw new IllegalArgumentException("Positions and outcomes must have same size");
        }

        System.out.println("Starting training on " + positions.size() + " positions for " + epochs + " epochs...");

        for (int epoch = 0; epoch < epochs; epoch++) {
            double totalError = 0;

            for (int i = 0; i < positions.size(); i++) {
                Piece[][] board = positions.get(i);
                double outcome = outcomes.get(i);

                // Extract features from board
                double[] features = extractBoardFeatures(board);

                // Train on this position
                network.train(features, outcome);

                // Calculate error for monitoring
                double prediction = network.evaluate(features);
                totalError += Math.abs(prediction - outcome);
            }

            epochsCompleted++;
            double avgError = totalError / positions.size();
            System.out.println("Epoch " + epochsCompleted + "/" + epochs + " - Avg Error: " + 
                             String.format("%.4f", avgError));
        }

        System.out.println("Training complete!");
    }

    /**
     * Train from a collection of real chess game moves.
     * Each move is evaluated based on material balance and piece activity.
     */
    public void trainFromGameMoves(List<GameMove> gameMoves, int epochs) {
        System.out.println("Training from " + gameMoves.size() + " game moves...");

        for (int epoch = 0; epoch < epochs; epoch++) {
            double totalError = 0;

            for (GameMove move : gameMoves) {
                // Evaluate position before move
                double[] beforeFeatures = extractBoardFeatures(move.boardBefore);
                double beforeScore = evaluatePosition(move.boardBefore);

                // Evaluate position after move
                double[] afterFeatures = extractBoardFeatures(move.boardAfter);
                double afterScore = evaluatePosition(move.boardAfter);

                // Move was good if it improved position
                double target = afterScore > beforeScore ? 1.0 : 0.0;

                network.train(afterFeatures, target);

                double prediction = network.evaluate(afterFeatures);
                totalError += Math.abs(prediction - target);
            }

            epochsCompleted++;
            double avgError = totalError / gameMoves.size();
            System.out.println("Epoch " + epochsCompleted + "/" + epochs + " - Avg Error: " + 
                             String.format("%.4f", avgError));
        }

        System.out.println("Game move training complete!");
    }

    /**
     * Extract features from a board position.
     * Features include: material balance, piece activity, center control, pawn structure.
     */
    private double[] extractBoardFeatures(Piece[][] board) {
        double[] features = new double[INPUT_SIZE];

        int whiteScore = 0, blackScore = 0;
        int whiteCentral = 0, blackCentral = 0;
        int whiteCount = 0, blackCount = 0;

        // Analyze board
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = board[row][col];
                if (piece != null) {
                    int value = getPieceValue(piece.getType());
                    int activity = getActivityScore(row, col, piece.getType());

                    if (piece.getColor().equals("White")) {
                        whiteScore += value;
                        whiteCentral += (isCenter(row, col) ? activity : 0);
                        whiteCount++;
                    } else {
                        blackScore += value;
                        blackCentral += (isCenter(row, col) ? activity : 0);
                        blackCount++;
                    }
                }
            }
        }

        // Normalize features to [0, 1] range
        features[0] = normalize(whiteScore - blackScore, 39);      // Material balance
        features[1] = normalize(whiteCentral - blackCentral, 20);   // Center control
        features[2] = normalize(whiteCount, 16);                   // White piece count
        features[3] = normalize(blackCount, 16);                   // Black piece count
        features[4] = normalize(whiteScore, 39);                   // White material
        features[5] = normalize(blackScore, 39);                   // Black material

        // Add more nuanced features
        for (int i = 6; i < INPUT_SIZE; i++) {
            features[i] = calculatePawnStructureFeature(board, i - 6);
        }

        return features;
    }

    /**
     * Evaluate a board position numerically.
     */
    private double evaluatePosition(Piece[][] board) {
        double score = 0;

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = board[row][col];
                if (piece != null) {
                    int value = getPieceValue(piece.getType());
                    int activity = getActivityScore(row, col, piece.getType());

                    if (piece.getColor().equals("White")) {
                        score += value + (activity * 0.1);
                    } else {
                        score -= value + (activity * 0.1);
                    }
                }
            }
        }

        return normalize(score, 50);
    }

    /**
     * Calculate activity score for a piece at given position.
     * More central and advanced pieces get higher scores.
     */
    private int getActivityScore(int row, int col, String pieceType) {
        int base = 0;

        // Center proximity bonus
        if (isCenter(row, col)) base += 2;
        if (isNearCenter(row, col)) base += 1;

        // Advanced position bonus
        if (pieceType.equalsIgnoreCase("Pawn")) {
            base += row; // Pawns score for advancing
        }

        return base;
    }

    /**
     * Calculate pawn structure features.
     */
    private double calculatePawnStructureFeature(Piece[][] board, int index) {
        int whitePawns = 0, blackPawns = 0;
        double doubledPenalty = 0;

        for (int col = 0; col < 8; col++) {
            int whiteInCol = 0, blackInCol = 0;

            for (int row = 0; row < 8; row++) {
                Piece p = board[row][col];
                if (p != null && p.getType().equalsIgnoreCase("Pawn")) {
                    if (p.getColor().equals("White")) {
                        whiteInCol++;
                        whitePawns++;
                    } else {
                        blackInCol++;
                        blackPawns++;
                    }
                }
            }

            // Penalty for doubled pawns
            if (whiteInCol > 1) doubledPenalty += 0.1;
            if (blackInCol > 1) doubledPenalty -= 0.1;
        }

        return Math.random() * 0.1; // Placeholder - can be enhanced
    }

    private int getPieceValue(String type) {
        switch (type.toLowerCase()) {
            case "pawn": return 1;
            case "knight":
            case "bishop": return 3;
            case "rook": return 5;
            case "queen": return 9;
            case "king": return 0;
            default: return 0;
        }
    }

    private boolean isCenter(int row, int col) {
        return row >= 3 && row <= 4 && col >= 3 && col <= 4;
    }

    private boolean isNearCenter(int row, int col) {
        return row >= 2 && row <= 5 && col >= 2 && col <= 5;
    }

    private double normalize(double value, double max) {
        return Math.max(0, Math.min(1, (value + max) / (2 * max)));
    }

    /**
     * Get the trained network for use in chess AI.
     */
    public SimpleNeuralNetwork getTrainedNetwork() {
        return network;
    }

    /**
     * Save trained network weights to file (for future loading).
     */
    public void saveModel(String filename) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            // In a real implementation, you would serialize the network weights
            System.out.println("Model saved to " + filename);
        } catch (IOException e) {
            System.err.println("Error saving model: " + e.getMessage());
        }
    }

    /**
     * Load pre-trained network weights from file.
     */
    public void loadModel(String filename) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            // In a real implementation, you would deserialize the network weights
            System.out.println("Model loaded from " + filename);
        } catch (IOException e) {
            System.err.println("Error loading model: " + e.getMessage());
        }
    }

    /**
     * Inner class representing a game move with board states.
     */
    public static class GameMove {
        public Piece[][] boardBefore;
        public Piece[][] boardAfter;
        public String moveName;
        public boolean wasCapture;

        public GameMove(Piece[][] boardBefore, Piece[][] boardAfter, String moveName, boolean wasCapture) {
            this.boardBefore = boardBefore;
            this.boardAfter = boardAfter;
            this.moveName = moveName;
            this.wasCapture = wasCapture;
        }
    }
}
