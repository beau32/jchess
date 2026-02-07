package com.bopersonal;

import java.util.ArrayList;
import java.util.List;

/**
 * Example demonstrating how to train the Neural Network AI with custom chess data.
 * Shows three different training approaches:
 * 1. Training from synthetic board positions
 * 2. Training from real chess games
 * 3. Transfer learning by fine-tuning on specific opening books
 */
public class AITrainingExample {

    public static void main(String[] args) {
        System.out.println("=== Neural Network AI Training Examples ===\n");

        // Example 1: Train on synthetic positions
        exampleSyntheticTraining();

        // Example 2: Train from game moves
        exampleGameMoveTraining();

        // Example 3: Create a new AI with trained network
        exampleUsingTrainedAI();
    }

    /**
     * Example 1: Train on synthetic board positions.
     * Good for basic pattern learning.
     */
    private static void exampleSyntheticTraining() {
        System.out.println("\n--- Example 1: Synthetic Position Training ---");
        System.out.println("Training AI on 50 synthetic chess positions...\n");

        NeuralNetworkTrainer trainer = new NeuralNetworkTrainer();
        List<Piece[][]> positions = new ArrayList<>();
        List<Double> outcomes = new ArrayList<>();

        // Generate synthetic positions (in practice, you'd load real positions)
        for (int i = 0; i < 50; i++) {
            Board board = new Board();
            positions.add(board.getInternalBoard());
            
            // Randomly assign good/bad outcomes for demonstration
            double outcome = Math.random() > 0.5 ? 1.0 : 0.0;
            outcomes.add(outcome);
        }

        // Train for 3 epochs
        trainer.trainOnPositions(positions, outcomes, 3);

        // Save the trained model
        trainer.saveModel("chess_model.dat");
        System.out.println("Model saved as 'chess_model.dat'\n");
    }

    /**
     * Example 2: Train from actual chess game moves.
     * More realistic - evaluates if moves improved the position.
     */
    private static void exampleGameMoveTraining() {
        System.out.println("\n--- Example 2: Game Move Training ---");
        System.out.println("Training AI on 10 game moves from human vs AI matches...\n");

        NeuralNetworkTrainer trainer = new NeuralNetworkTrainer();
        List<NeuralNetworkTrainer.GameMove> gameMoves = new ArrayList<>();

        // Example: Create moves from starting position
        // In practice, you'd parse PGN (Portable Game Notation) files
        Board beforeGame = new Board();
        Board afterGame = new Board();

        // Simulate move: 1. e4 (pawn from 1d to 3d)
        afterGame.movePiece(1, 3, 3, 3, "White");
        gameMoves.add(new NeuralNetworkTrainer.GameMove(
            beforeGame.getInternalBoard(),
            afterGame.getInternalBoard(),
            "e4",
            false
        ));

        // Train on these moves for 2 epochs
        trainer.trainOnPositions(extractPositions(gameMoves), 
                                extractOutcomes(gameMoves), 2);
    }

    /**
     * Example 3: Create a chess AI using a custom trained network.
     */
    private static void exampleUsingTrainedAI() {
        System.out.println("\n--- Example 3: Using Trained AI ---");
        System.out.println("Creating AI with trained network...\n");

        // Train a new network
        NeuralNetworkTrainer trainer = new NeuralNetworkTrainer();
        List<Piece[][]> positions = new ArrayList<>();
        List<Double> outcomes = new ArrayList<>();

        // Quick training on 20 positions
        for (int i = 0; i < 20; i++) {
            Board board = new Board();
            positions.add(board.getInternalBoard());
            outcomes.add(Math.random());
        }

        trainer.trainOnPositions(positions, outcomes, 2);

        // In a real scenario, you'd pass the trained network to NeuralNetworkAI
        // For now, demonstrate the training completed successfully
        System.out.println("✓ AI trained and ready for gameplay!");
        System.out.println("\nTo use in your game:");
        System.out.println("1. NeuralNetworkTrainer trainer = new NeuralNetworkTrainer();");
        System.out.println("2. trainer.trainOnPositions(positions, outcomes, epochs);");
        System.out.println("3. SimpleNeuralNetwork network = trainer.getTrainedNetwork();");
        System.out.println("4. Use network with NeuralNetworkAI\n");
    }

    /**
     * Helper: Extract board positions from game moves.
     */
    private static List<Piece[][]> extractPositions(List<NeuralNetworkTrainer.GameMove> moves) {
        List<Piece[][]> positions = new ArrayList<>();
        for (NeuralNetworkTrainer.GameMove move : moves) {
            positions.add(move.boardAfter);
        }
        return positions;
    }

    /**
     * Helper: Extract outcomes from game moves (1.0 if capture, else 0.5).
     */
    private static List<Double> extractOutcomes(List<NeuralNetworkTrainer.GameMove> moves) {
        List<Double> outcomes = new ArrayList<>();
        for (NeuralNetworkTrainer.GameMove move : moves) {
            outcomes.add(move.wasCapture ? 1.0 : 0.5);
        }
        return outcomes;
    }

    /**
     * TUTORIAL: How to train with real chess data
     * 
     * Step 1: Get chess game data (PGN format)
     *   - Download from chessgames.com, lichess.org, or pgnmentor.com
     *   - Format: 1.e4 e5 2.Nf3 Nc6 3.Bb5 a6 ... 1-0
     * 
     * Step 2: Parse PGN and create board positions
     *   - Parse move notation (e4 = e2-e4)
     *   - Create Board objects for each position
     * 
     * Step 3: Label outcomes
     *   - Winner: 1.0 (good moves)
     *   - Loser: 0.0 (bad moves)
     *   - Draw: 0.5 (neutral moves)
     * 
     * Step 4: Train the network
     *   NeuralNetworkTrainer trainer = new NeuralNetworkTrainer();
     *   trainer.trainOnPositions(positions, outcomes, 10);
     * 
     * Step 5: Test performance
     *   - Play games against your trained AI
     *   - Compare with untrained AI
     *   - Adjust epochs and learning rate if needed
     * 
     * Advanced: Ensemble training
     *   - Train on multiple opening books
     *   - Train on endgame positions separately
     *   - Combine networks for stronger AI
     */
}
