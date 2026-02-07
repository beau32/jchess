package com.bopersonal;

import java.util.Random;

/**
 * A simple feed-forward neural network for chess position evaluation.
 * Single hidden layer with configurable neurons.
 */
public class SimpleNeuralNetwork {
    private double[][] weightsInputHidden;
    private double[][] weightsHiddenOutput;
    private double[] biasHidden;
    private double[] biasOutput;
    private int inputSize;
    private int hiddenSize;
    private static final double LEARNING_RATE = 0.01;
    private Random random;

    public SimpleNeuralNetwork(int inputSize, int hiddenSize) {
        this.inputSize = inputSize;
        this.hiddenSize = hiddenSize;
        this.random = new Random(42); // Fixed seed for reproducibility
        
        initializeWeights();
    }

    private void initializeWeights() {
        weightsInputHidden = new double[inputSize][hiddenSize];
        weightsHiddenOutput = new double[hiddenSize][1];
        biasHidden = new double[hiddenSize];
        biasOutput = new double[1];

        // Xavier initialization
        double limitInput = Math.sqrt(6.0 / (inputSize + hiddenSize));
        for (int i = 0; i < inputSize; i++) {
            for (int j = 0; j < hiddenSize; j++) {
                weightsInputHidden[i][j] = random.nextDouble() * 2 * limitInput - limitInput;
            }
        }

        double limitHidden = Math.sqrt(6.0 / (hiddenSize + 1));
        for (int i = 0; i < hiddenSize; i++) {
            weightsHiddenOutput[i][0] = random.nextDouble() * 2 * limitHidden - limitHidden;
            biasHidden[i] = 0.0;
        }
        biasOutput[0] = 0.0;
    }

    /**
     * Forward pass: input -> hidden (ReLU) -> output (sigmoid)
     */
    public double evaluate(double[] input) {
        // Input to hidden
        double[] hidden = new double[hiddenSize];
        for (int j = 0; j < hiddenSize; j++) {
            double sum = biasHidden[j];
            for (int i = 0; i < inputSize; i++) {
                sum += input[i] * weightsInputHidden[i][j];
            }
            hidden[j] = relu(sum); // ReLU activation
        }

        // Hidden to output
        double output = biasOutput[0];
        for (int j = 0; j < hiddenSize; j++) {
            output += hidden[j] * weightsHiddenOutput[j][0];
        }

        return sigmoid(output); // Sigmoid output [0, 1]
    }

    /**
     * Train the network on a single example.
     * @param input Board state features
     * @param target Expected output (0=bad move, 1=good move)
     */
    public void train(double[] input, double target) {
        // Forward pass with saved activations
        double[] hidden = new double[hiddenSize];
        for (int j = 0; j < hiddenSize; j++) {
            double sum = biasHidden[j];
            for (int i = 0; i < inputSize; i++) {
                sum += input[i] * weightsInputHidden[i][j];
            }
            hidden[j] = relu(sum);
        }

        double output = biasOutput[0];
        for (int j = 0; j < hiddenSize; j++) {
            output += hidden[j] * weightsHiddenOutput[j][0];
        }
        double predicted = sigmoid(output);

        // Backpropagation
        double outputError = predicted - target;
        double outputDelta = outputError * sigmoidDerivative(predicted);

        // Update hidden -> output weights
        for (int j = 0; j < hiddenSize; j++) {
            weightsHiddenOutput[j][0] -= LEARNING_RATE * outputDelta * hidden[j];
        }
        biasOutput[0] -= LEARNING_RATE * outputDelta;

        // Update input -> hidden weights
        for (int j = 0; j < hiddenSize; j++) {
            double hiddenError = outputDelta * weightsHiddenOutput[j][0];
            double hiddenDelta = hiddenError * reluDerivative(hidden[j]);

            for (int i = 0; i < inputSize; i++) {
                weightsInputHidden[i][j] -= LEARNING_RATE * hiddenDelta * input[i];
            }
            biasHidden[j] -= LEARNING_RATE * hiddenDelta;
        }
    }

    private double relu(double x) {
        return Math.max(0, x);
    }

    private double reluDerivative(double x) {
        return x > 0 ? 1 : 0;
    }

    private double sigmoid(double x) {
        return 1.0 / (1.0 + Math.exp(-x));
    }

    private double sigmoidDerivative(double sigmoid) {
        return sigmoid * (1 - sigmoid);
    }
}
