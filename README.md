# Chess Game

A feature-rich chess game with multiple AI opponents, network play, and both CLI and GUI modes.

## Features

- **Multiple Game Modes:**
  - Human vs Human (CLI/GUI)
  - Human vs Heuristic AI (CLI)
  - Human vs Neural Network AI (CLI)
  - Network multiplayer (host/join) (CLI)

- **Two Interface Options:**
  - Command-Line Interface (CLI) - Text-based with colored board
  - Graphical User Interface (GUI) - Visual board with Unicode chess pieces

- **Chess Rules:**
  - Check detection - alerts when a king is under attack
  - Automatic game ending when king is captured (checkmate)
  - Move validation for all piece types

- **AI Opponents:**
  - Standard heuristic AI with strategic move selection
  - Neural network AI with learning capabilities

- **Network Play:**
  - Host games on a local network
  - Join games hosted by others

## Running the Game

### Quick Start

**CLI Mode (default):**
```bash
java -jar target/chess-1.0-SNAPSHOT.jar
# or
java -cp target/classes com.bopersonal.ainchess
```

**GUI Mode:**
```bash
java -jar target/chess-1.0-SNAPSHOT.jar --gui
# or
java -cp target/classes com.bopersonal.ainchess --gui
```

### Command-Line Arguments

The game accepts the following arguments:

- `--cli` or `cli` - Launch in command-line mode (default if no argument provided)
- `--gui` or `gui` - Launch in graphical mode with visual chess board

### Examples

```bash
# CLI mode - all game types available
java -jar target/chess-1.0-SNAPSHOT.jar --cli

# GUI mode - Human vs Human with graphical board
java -jar target/chess-1.0-SNAPSHOT.jar --gui

# Default (CLI mode)
java -jar target/chess-1.0-SNAPSHOT.jar
```

## Game Modes

### CLI Mode

Text-based interface with 5 game modes:
1. **Human vs Human** - Local two-player game
2. **Human vs AI** - Play against heuristic AI
3. **Human vs Neural Network AI** - Play against learning AI
4. **Host Network Game** - Host a multiplayer game
5. **Join Network Game** - Join a hosted game

### GUI Mode

Visual interface with graphical chess board:
- **Human vs Human** - Click-to-move interface with Unicode chess pieces
- Other modes (AI, Network) are currently available in CLI mode only

## Building from Source

```bash
# Compile
javac -d target/classes src/main/java/com/bopersonal/*.java

# Create JAR
jar cfm target/chess-1.0-SNAPSHOT.jar target/MANIFEST.MF -C target/classes .
```

## Network Play

### Hosting a Game

1. Launch in CLI mode
2. Select option 4 (Host Network Game)
3. Enter your name
4. Specify a port (default: 5000)
5. Wait for opponent to connect

### Joining a Game

1. Launch in CLI mode
2. Select option 5 (Join Network Game)
3. Enter your name
4. Enter host address (e.g., `localhost` or IP address)
5. Enter port (default: 5000)

### Chat During Network Games

During network multiplayer games, you can chat with your opponent:
- Type `/` followed by your message to send a chat message
- Example: `/Good luck!` or `/Nice move!`
- Chat messages are sent immediately without waiting for your turn
- Received messages appear as `[Chat] OpponentName: message`

## Controls

### CLI Mode
- Enter moves in format: `fromRow fromCol toRow toCol`
- Example: `1 a 2 a` (move piece from row 1, column a to row 2, column a)
- Type `history` to view move history
- Type `quit` to exit
- **Network games only:** Type `/message` to send a chat message to your opponent

### GUI Mode
- Click a piece to select it
- Click destination square to move
- Use "Show History" button to view all moves
- Use "Quit" button to exit

## Game Rules

### Check and Checkmate
- **Check:** When a king is under attack, the game alerts the player with "CHECK!"
  - In CLI mode: Alert message displayed in terminal
  - In GUI mode: Alert dialog appears
  - In network games: Alert sent to both players
  
- **Checkmate:** The game automatically ends when a king is captured
  - Winner is announced immediately
  - Final board state is displayed
  - Game history is automatically saved
  - No further moves are allowed

### Move Validation
- All piece movements are validated according to standard chess rules
- Cannot move into positions that capture your own pieces
- Movement patterns are enforced for each piece type (Pawn, Knight, Bishop, Rook, Queen, King)

## Game History

All games are automatically saved to local files when you quit. History files are stored in the `game_history/` directory with timestamps as filenames:

- **Format:** `game_history/game_YYYY-MM-DD_HH-mm-ss.txt`
- **Example:** `game_history/game_2026-02-08_14-30-45.txt`

Each history file contains:
- Date and time of the game
- Player names and colors
- Total number of moves
- Complete move-by-move history with notation

History files are saved for all game modes (Human vs Human, AI, Network).

## AI Training

The Neural Network AI can be trained using the `NeuralNetworkTrainer` class. See `AI_TRAINING_GUIDE.md` for details.

## Requirements

- Java 21 (LTS)
- Maven (optional, for building with pom.xml)

## Project Structure

```
src/main/java/com/bopersonal/
├── ainchess.java              # Main entry point with CLI parameter support
├── Board.java                 # Chess board logic
├── Piece.java                 # Chess piece movement rules
├── Player.java                # Player representation
├── ChessGame.java             # Human vs Human (CLI)
├── ChessGameAI.java           # Human vs AI (CLI)
├── ChessGameNNAI.java         # Human vs Neural Network AI (CLI)
├── ChessGameGUI.java          # Human vs Human (GUI)
├── ChessBoardGUI.java         # Graphical chess board
├── AI.java                    # Heuristic AI engine
├── NeuralNetworkAI.java       # Neural network AI
├── SimpleNeuralNetwork.java   # Neural network implementation
├── NeuralNetworkTrainer.java  # AI training framework
├── NetworkServer.java         # Network server for hosting
├── NetworkClient.java         # Network client for joining
└── NetworkedChessGame.java    # Network game controller
```

## License

Educational project for learning Java game development.
