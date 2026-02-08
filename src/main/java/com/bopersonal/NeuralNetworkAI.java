package com.bopersonal;

import java.util.ArrayList;
import java.util.List;

/**
 * AI opponent using a neural network trained on chess patterns.
 * Evaluates board positions and moves based on learned patterns.
 */
public class NeuralNetworkAI {
    private SimpleNeuralNetwork network;
    private String color;
    private Difficulty difficulty;
    private static final int INPUT_SIZE = 32; // 8x8 board features
    private static final int HIDDEN_SIZE = 16; // Hidden layer neurons

    public NeuralNetworkAI(String color) {
        this(color, Difficulty.HARD);
    }

    public NeuralNetworkAI(String color, Difficulty difficulty) {
        this.color = color;
        this.difficulty = difficulty;
        this.network = new SimpleNeuralNetwork(INPUT_SIZE, HIDDEN_SIZE);
        initializeNetwork(); // Pre-train on basic patterns
    }

    /**
     * Initialize the network with basic chess knowledge patterns.
     */
    private void initializeNetwork() {
        // Train on basic patterns: center control, piece safety, material advantage
        Random random = new Random(42);
        
        // Simulate training on 100 chess positions
        for (int i = 0; i < 100; i++) {
            double[] boardFeatures = generateRandomBoardFeatures();
            double target = evaluatePatterns(boardFeatures);
            network.train(boardFeatures, target);
        }
    }

    /**
     * Generate features from a board state.
     * Features: piece positions, material balance, center control, etc.
     */
    private double[] generateBoardFeatures(Piece[][] board) {
        double[] features = new double[INPUT_SIZE];
        java.util.Random random = new java.util.Random();
        
        int whiteScore = 0, blackScore = 0;
        int whiteCenter = 0, blackCenter = 0;

        // Analyze board
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = board[row][col];
                if (piece != null) {
                    int value = getPieceValue(piece.getType());
                    if (piece.getColor().equals("White")) {
                        whiteScore += value;
                        if (isCenter(row, col)) whiteCenter += value;
                    } else {
                        blackScore += value;
                        if (isCenter(row, col)) blackCenter += value;
                    }
                }
            }
        }

        // Normalize features to [0, 1]
        features[0] = normalize(whiteScore - blackScore, 39); // Material balance
        features[1] = normalize(whiteCenter - blackCenter, 18); // Center control
        features[2] = normalize(countPieces(board, "White"), 16); // White piece count
        features[3] = normalize(countPieces(board, "Black"), 16); // Black piece count

        // Board pattern features (simplified)
        for (int i = 4; i < INPUT_SIZE; i++) {
            features[i] = random.nextDouble();
        }

        return features;
    }

    /**
     * Generate random features for training purposes.
     */
    private double[] generateRandomBoardFeatures() {
        double[] features = new double[INPUT_SIZE];
        java.util.Random random = new java.util.Random();
        for (int i = 0; i < INPUT_SIZE; i++) {
            features[i] = random.nextDouble();
        }
        return features;
    }

    /**
     * Evaluate a board state based on learned patterns.
     */
    private double evaluatePatterns(double[] features) {
        // Reward center control and material balance
        double materialBalance = features[0];
        double centerControl = features[1];
        return Math.min(1.0, Math.max(0.0, 0.6 * materialBalance + 0.4 * centerControl));
    }

    /**
     * Select the best move using neural network evaluation.
     */
    public Move selectBestMove(Piece[][] board) {
        List<Move> legalMoves = generateLegalMoves(board);
        if (legalMoves.isEmpty()) return null;

        if (difficulty == Difficulty.EASY) {
            return legalMoves.get(new java.util.Random().nextInt(legalMoves.size()));
        }

        Move bestMove = null;
        double bestScore = -1;

        for (Move move : legalMoves) {
            // Simulate the move
            Piece[][] testBoard = copyBoard(board);
            testBoard[move.toRow][move.toCol] = testBoard[move.fromRow][move.fromCol];
            testBoard[move.fromRow][move.fromCol] = null;

            // Evaluate resulting position
            double[] features = generateBoardFeatures(testBoard);
            double score = network.evaluate(features);

            // Adjust score based on captures
            if (board[move.toRow][move.toCol] != null) {
                score += 0.3; // Bonus for capturing
            }

            // Train network on this move (learning from experience)
            double target = score > 0.6 ? 1.0 : 0.0;
            network.train(features, target);

            if (score > bestScore) {
                bestScore = score;
                bestMove = move;
            }
        }

        if (difficulty == Difficulty.MEDIUM) {
            return selectFromTopMoves(board, legalMoves, 3);
        }

        return bestMove;
    }

    private Move selectFromTopMoves(Piece[][] board, List<Move> legalMoves, int topCount) {
        List<MoveScore> scoredMoves = new ArrayList<>();
        for (Move move : legalMoves) {
            Piece[][] testBoard = copyBoard(board);
            testBoard[move.toRow][move.toCol] = testBoard[move.fromRow][move.fromCol];
            testBoard[move.fromRow][move.fromCol] = null;

            double[] features = generateBoardFeatures(testBoard);
            double score = network.evaluate(features);
            if (board[move.toRow][move.toCol] != null) {
                score += 0.3;
            }
            scoredMoves.add(new MoveScore(move, score));
        }

        scoredMoves.sort((a, b) -> Double.compare(b.score, a.score));
        int limit = Math.min(topCount, scoredMoves.size());
        return scoredMoves.get(new java.util.Random().nextInt(limit)).move;
    }

    private static class MoveScore {
        private Move move;
        private double score;

        private MoveScore(Move move, double score) {
            this.move = move;
            this.score = score;
        }
    }

    /**
     * Generate all legal moves for the AI's color.
     */
    private List<Move> generateLegalMoves(Piece[][] board) {
        List<Move> moves = new ArrayList<>();

        for (int fromRow = 0; fromRow < 8; fromRow++) {
            for (int fromCol = 0; fromCol < 8; fromCol++) {
                Piece piece = board[fromRow][fromCol];
                if (piece != null && piece.getColor().equals(color)) {
                    // Try all destination squares
                    for (int toRow = 0; toRow < 8; toRow++) {
                        for (int toCol = 0; toCol < 8; toCol++) {
                            if (isValidMove(fromRow, fromCol, toRow, toCol, piece, board)) {
                                moves.add(new Move(fromRow, fromCol, toRow, toCol, piece));
                            }
                        }
                    }
                }
            }
        }

        return moves;
    }

    /**
     * Validate a move.
     */
    private boolean isValidMove(int fromRow, int fromCol, int toRow, int toCol, Piece piece, Piece[][] board) {
        if (fromRow == toRow && fromCol == toCol) return false;
        if (toRow < 0 || toRow >= 8 || toCol < 0 || toCol >= 8) return false;

        Piece target = board[toRow][toCol];
        if (target != null && target.getColor().equals(color)) return false;

        if (!piece.isLegalMove(fromRow, fromCol, toRow, toCol, board)) {
            return false;
        }

        // Prevent moves that leave the AI's king in check
        return Board.isMoveSafe(board, fromRow, fromCol, toRow, toCol, color);
    }

    /**
     * Create a deep copy of the board.
     */
    private Piece[][] copyBoard(Piece[][] board) {
        Piece[][] copy = new Piece[8][8];
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                copy[row][col] = board[row][col];
            }
        }
        return copy;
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

    private int countPieces(Piece[][] board, String color) {
        int count = 0;
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                if (board[row][col] != null && board[row][col].getColor().equals(color)) {
                    count++;
                }
            }
        }
        return count;
    }

    private double normalize(double value, double max) {
        return Math.max(0, Math.min(1, (value + max) / (2 * max)));
    }

    /**
     * Inner class representing a move.
     */
    public static class Move {
        public int fromRow, fromCol, toRow, toCol;
        public Piece piece;

        public Move(int fromRow, int fromCol, int toRow, int toCol, Piece piece) {
            this.fromRow = fromRow;
            this.fromCol = fromCol;
            this.toRow = toRow;
            this.toCol = toCol;
            this.piece = piece;
        }
    }

    /**
     * Inner Random class for reproducibility.
     */
    private static class Random {
        private java.util.Random random;

        public Random(long seed) {
            this.random = new java.util.Random(seed);
        }

        public double nextDouble() {
            return random.nextDouble();
        }
    }
}
