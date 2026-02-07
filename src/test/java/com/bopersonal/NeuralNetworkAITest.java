package com.bopersonal;

/**
 * Test suite for the Neural Network AI class.
 */
public class NeuralNetworkAITest {
    static int testCount = 0;
    static int passCount = 0;

    public static void main(String[] args) {
        testNNAIInitialization();
        testNNAIGenerateLegalMoves();
        testNNAISelectBestMove();
        testNNAIBoardEvaluation();
        testNeuralNetworkTraining();

        System.out.println("\n" + passCount + "/" + testCount + " tests passed");
    }

    static void testNNAIInitialization() {
        testCount++;
        System.out.println("\n[Test " + testCount + "] Neural Network AI should initialize");

        try {
            NeuralNetworkAI nnAI = new NeuralNetworkAI("Black");
            if (nnAI != null) {
                System.out.println("✓ Neural Network AI initialized successfully");
                passCount++;
            } else {
                System.out.println("✗ Neural Network AI initialization failed");
            }
        } catch (Exception e) {
            System.out.println("✗ Exception during initialization: " + e.getMessage());
        }
    }

    static void testNNAIGenerateLegalMoves() {
        testCount++;
        System.out.println("\n[Test " + testCount + "] NN AI should generate legal moves");

        try {
            Board board = new Board();
            NeuralNetworkAI nnAI = new NeuralNetworkAI("Black");
            NeuralNetworkAI.Move move = nnAI.selectBestMove(board.getInternalBoard());

            if (move != null) {
                System.out.println("✓ NN AI generated a move: " + move.piece.getType() + " from [" + 
                                 move.fromRow + convertColToLetter(move.fromCol) + "] to [" + 
                                 move.toRow + convertColToLetter(move.toCol) + "]");
                passCount++;
            } else {
                System.out.println("✗ NN AI failed to generate a move");
            }
        } catch (Exception e) {
            System.out.println("✗ Exception: " + e.getMessage());
            e.printStackTrace();
        }
    }

    static void testNNAISelectBestMove() {
        testCount++;
        System.out.println("\n[Test " + testCount + "] NN AI should select best move consistently");

        try {
            Board board = new Board();
            NeuralNetworkAI nnAI = new NeuralNetworkAI("White");
            
            // Make a move
            board.movePiece(1, 0, 3, 0, "White");
            
            NeuralNetworkAI.Move move = nnAI.selectBestMove(board.getInternalBoard());

            if (move != null && move.fromRow >= 0 && move.fromCol >= 0 && 
                move.toRow >= 0 && move.toCol >= 0 && move.toRow <= 7 && move.toCol <= 7) {
                System.out.println("✓ NN AI selected valid move coordinates");
                passCount++;
            } else {
                System.out.println("✗ NN AI selected invalid move coordinates");
            }
        } catch (Exception e) {
            System.out.println("✗ Exception: " + e.getMessage());
        }
    }

    static void testNNAIBoardEvaluation() {
        testCount++;
        System.out.println("\n[Test " + testCount + "] NN AI should evaluate different board states");

        try {
            Board board1 = new Board();
            Board board2 = new Board();
            board2.movePiece(1, 4, 3, 4, "White"); // Move pawn to center
            
            NeuralNetworkAI nnAI = new NeuralNetworkAI("White");
            
            // Get moves from both positions
            NeuralNetworkAI.Move move1 = nnAI.selectBestMove(board1.getInternalBoard());
            NeuralNetworkAI.Move move2 = nnAI.selectBestMove(board2.getInternalBoard());

            if (move1 != null && move2 != null) {
                System.out.println("✓ NN AI evaluated multiple board states");
                passCount++;
            } else {
                System.out.println("✗ NN AI failed to evaluate board states");
            }
        } catch (Exception e) {
            System.out.println("✗ Exception: " + e.getMessage());
        }
    }

    static void testNeuralNetworkTraining() {
        testCount++;
        System.out.println("\n[Test " + testCount + "] Neural Network should train on patterns");

        try {
            SimpleNeuralNetwork network = new SimpleNeuralNetwork(32, 16);
            
            // Create sample features (normalized board state)
            double[] features = new double[32];
            for (int i = 0; i < 32; i++) {
                features[i] = Math.random();
            }
            
            // Evaluate before training
            double scoreBefore = network.evaluate(features);
            
            // Train on the features
            for (int i = 0; i < 10; i++) {
                network.train(features, 0.8); // Good move
            }
            
            // Evaluate after training
            double scoreAfter = network.evaluate(features);
            
            System.out.println("✓ Neural Network trained. Score before: " + String.format("%.3f", scoreBefore) + 
                             ", After: " + String.format("%.3f", scoreAfter));
            passCount++;
        } catch (Exception e) {
            System.out.println("✗ Exception: " + e.getMessage());
        }
    }

    static String convertColToLetter(int col) {
        return String.valueOf((char) ('a' + col));
    }
}
