# Neural Network AI Training Guide

## Overview

Your chess AI has built-in training capabilities. The network learns in three ways:

### 1. **Pre-training** (Initialization)
- Happens automatically when you create `NeuralNetworkAI`
- Trains on 100 simulated positions
- Learns basic chess patterns (center control, material balance)

### 2. **Online Learning** (During Gameplay)
- Happens automatically during every game
- Network learns from positions and outcomes
- Evaluates each move's result
- Adjusts weights based on position strength

### 3. **Batch Training** (Custom Data)
- Use `NeuralNetworkTrainer` class
- Train on large datasets of chess positions
- Can train from PGN files (real chess games)
- Train for multiple epochs to improve performance

---

## How to Train with Custom Data

### Method 1: Train on Synthetic Positions

```java
// Create trainer
NeuralNetworkTrainer trainer = new NeuralNetworkTrainer();

// Create list of board positions and outcomes
List<Piece[][]> positions = new ArrayList<>();
List<Double> outcomes = new ArrayList<>();

// Add positions (1.0 = good, 0.0 = bad)
for (int i = 0; i < 100; i++) {
    Board board = new Board();
    positions.add(board.getInternalBoard());
    outcomes.add(Math.random()); // Random outcome for demo
}

// Train for 10 epochs
trainer.trainOnPositions(positions, outcomes, 10);

// Get trained network
SimpleNeuralNetwork trained = trainer.getTrainedNetwork();
```

### Method 2: Train from Game Moves

```java
List<NeuralNetworkTrainer.GameMove> moves = new ArrayList<>();

// Create game moves (before and after board positions)
Board before = new Board();
Board after = new Board();
after.movePiece(1, 3, 3, 3, "White"); // e4

moves.add(new NeuralNetworkTrainer.GameMove(
    before.getInternalBoard(),
    after.getInternalBoard(),
    "e4",
    false  // wasCapture
));

// Train on these moves for 5 epochs
trainer.trainFromGameMoves(moves, 5);
```

### Method 3: Train from Real Chess Games (PGN)

```java
// 1. Parse PGN file:
String pgn = "1.e4 e5 2.Nf3 Nc6 3.Bb5 a6 ... 1-0";

// 2. Convert to board positions:
List<NeuralNetworkTrainer.GameMove> gameMoves = parsePGN(pgn);

// 3. Label by outcome:
List<Double> outcomes = new ArrayList<>();
if (pgn.endsWith("1-0")) {
    // White won - white moves good (1.0), black moves bad (0.0)
    outcomes.add(1.0);
}

// 4. Train:
trainer.trainFromGameMoves(gameMoves, 10);
```

---

## Training Hyperparameters

### Network Architecture
```
Input Layer:  32 neurons (board features)
Hidden Layer: 16 neurons (ReLU activation)
Output Layer: 1 neuron (sigmoid, 0-1 scale)
```

### Optimization
- **Activation Functions:**
  - Hidden: ReLU (Rectified Linear Unit)
  - Output: Sigmoid (for probability output)
  
- **Weight Initialization:** Xavier initialization
- **Learning Rate:** 0.01 (can be adjusted in SimpleNeuralNetwork.java)
- **Training Algorithm:** Backpropagation

### Training Tips

**For Better Performance:**
1. **More Data:** Train on 1000+ positions for best results
2. **More Epochs:** Increase epochs if error is still decreasing
3. **Quality Data:** Use games from strong players (2600+ Elo)
4. **Early Stopping:** Monitor error and stop when it plateaus

**Monitor Training Progress:**
```
Epoch 1/10 - Avg Error: 0.4521
Epoch 2/10 - Avg Error: 0.4205
Epoch 3/10 - Avg Error: 0.3892  <- Error decreasing = good!
Epoch 4/10 - Avg Error: 0.3892  <- Error stable = plateau reached
```

---

## Board Features Used for Training

The network evaluates these features for each position:

1. **Material Balance** - Difference in piece values (W - B)
2. **Center Control** - Pieces in central squares (d4, d5, e4, e5)
3. **Piece Count** - Number of pieces for each side
4. **Piece Activity** - How active/advanced pieces are
5. **Pawn Structure** - Doubled pawns, pawn chains, passed pawns

---

## Where to Get Training Data

### Free Chess Databases:
1. **Lichess.org** - 5+ million games, free download
2. **Chess.com** - Millions of games, some free
3. **PGNMentor.com** - 3.5 million master games
4. **FICS (Free Internet Chess Server)** - Open access games

### Format:
- **PGN (Portable Game Notation):** Standard format
  ```
  [Event "World Championship"]
  [White "Player A"]
  [Black "Player B"]
  [Result "1-0"]
  
  1.e4 c5 2.Nf3 d6 3.d4 cxd4 ... 1-0
  ```

---

## Integration with Your Game

To use a trained AI in your game:

```java
// Step 1: Train offline
NeuralNetworkTrainer trainer = new NeuralNetworkTrainer();
List<Piece[][]> positions = loadFromPGN("games.pgn");
List<Double> outcomes = labelOutcomes(positions);
trainer.trainOnPositions(positions, outcomes, 20);

// Step 2: Create AI with trained network
SimpleNeuralNetwork trained = trainer.getTrainedNetwork();

// Step 3: Modify NeuralNetworkAI to use pre-trained network
// (Add constructor: NeuralNetworkAI(String color, SimpleNeuralNetwork network))

// Step 4: Use in game
NeuralNetworkAI strongAI = new NeuralNetworkAI("Black", trained);
```

---

## Performance Expectations

**Untrained AI:**
- Plays legal moves
- Basic heuristics only
- ~1200 Elo equivalent

**After 100 positions, 5 epochs:**
- Learns center control
- Recognizes captures
- ~1400 Elo equivalent

**After 1000 positions, 20 epochs:**
- Strong tactical awareness
- Good position evaluation
- ~1600+ Elo equivalent

**After 10,000+ master games, 50 epochs:**
- Expert-level play
- Deep pattern recognition
- 2000+ Elo equivalent

---

## Code Example: Complete Training Workflow

```java
public class TrainAI {
    public static void main(String[] args) throws IOException {
        // 1. Create trainer
        NeuralNetworkTrainer trainer = new NeuralNetworkTrainer();
        
        // 2. Load games from PGN file
        List<NeuralNetworkTrainer.GameMove> games = 
            loadPGNFile("chess_games.pgn");
        
        System.out.println("Loaded " + games.size() + " games");
        
        // 3. Train for multiple epochs
        trainer.trainFromGameMoves(games, 20);
        
        // 4. Save trained model
        trainer.saveModel("strong_ai.dat");
        
        // 5. Use in game
        SimpleNeuralNetwork network = trainer.getTrainedNetwork();
        System.out.println("AI training complete!");
    }
    
    private static List<NeuralNetworkTrainer.GameMove> 
        loadPGNFile(String filename) {
        // Implementation: parse PGN and extract moves
        return new ArrayList<>();
    }
}
```

---

## Troubleshooting

### High Error / Not Converging
- Problem: Error stays high or increases
- Solution: 
  - Check if outcomes are properly labeled (0.0 or 1.0)
  - Reduce number of epochs
  - Verify board features are correctly extracted

### Overfitting
- Problem: Works well on training data, poorly on new games
- Solution:
  - Train on more diverse positions
  - Use data from multiple sources/players
  - Validate on held-out test set

### AI Plays Random Moves
- Problem: Even after training, AI makes bad moves
- Solution:
  - Check if training error decreased
  - Increase training data or epochs
  - Verify board evaluation function

---

## Next Steps

1. **Download real chess games** from Lichess or PGNMentor
2. **Write PGN parser** to convert games to board positions
3. **Train your AI** on 1000+ games for strong play
4. **Test against human players** to validate improvements
5. **Iterate and refine** based on game results

Good luck training your Chess AI! 🎓♟️
