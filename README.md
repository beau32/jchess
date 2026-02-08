# JChess Application

A comprehensive Java-based chess game featuring multiple game modes, AI opponents, Stockfish engine integration, and competitive timing controls.

## Features

### Game Modes

- **Human vs Human**: Local two-player chess on the same device
- **Human vs AI**: Play against a built-in AI opponent with adjustable difficulty levels
- **Human vs Neural Network AI (NNAI)**: Challenge a neural network-based AI
- **Human vs Stockfish**: Play against the powerful open-source Stockfish chess engine
- **Network Play (Host)**: Host a networked game for remote players with chat
- **Network Play (Join)**: Join a networked game hosted by another player

### User Interfaces

- **GUI Mode**: Full graphical interface with clickable chessboard and intuitive controls
- **CLI Mode**: Command-line interface for terminal-based gameplay

### Timing & Competition

- **Time Controls**: 10 presets including:
  - Unlimited (classical)
  - Bullet (1/3 minutes)
  - Blitz (5/10 minutes)
  - Rapid (15/25 minutes)
  - Classical (30/60/180 minutes)
- **Live Timer Display**: Real-time countdown display for both players on the left side of buttons
- **Time Expiry Handling**: Automatic game over when time runs out
- **Per-Player Time Tracking**: Each player has independent time allocation

### Game Features

- **Move Validation**: Enforces all chess rules including:
  - Check and checkmate detection
  - Stalemate detection
  - Pawn promotion
  - Castling rights
  - Invalid move prevention with detailed error messages
- **Check Position Reporting**: Error messages display which piece is delivering check (e.g., "Attacked by: Queen at e4")
- **Undo Functionality**: Revert moves with detailed logging (from/to positions)
- **Game History**: Automatic saving of all game moves with:
  - Player names
  - All moves with coordinates
  - Undo operations logged
  - Game result (checkmate, stalemate, or manual quit)
- **Move History Display**: View all moves played in the current game
- **Intuitive Move Entry**: Click-based in GUI, coordinate-based in CLI

### AI Features

- **Difficulty Levels**: 
  - Easy, Medium, Hard (built-in AI)
  - Levels 1-8 (Stockfish engine with descriptive names: Novice, Intermediate, Expert, Superhuman, etc.)
- **Responsive AI**: Immediate move generation for quick gameplay
- **Stockfish Integration**: UCI-compliant engine support for powerful play

### Configuration

- **Unified Setup Dialog**: Single configuration window for all game settings:
  - Game mode selection
  - Player names
  - Difficulty level (AI games)
  - Time control settings
  - Network settings (host/port for networked games)
- **Remember Settings**: Checkbox to save your last used configuration for quick game startup
- **Dynamic Field Management**: Form automatically shows/hides fields based on selected game mode
- **Table-Style Form**: Clean, left-aligned input fields with label-input separation
- **Inline Error Messages**: Red error text appears directly in dialog for validation feedback

### UI Enhancements

- **Larger Window**: 20% wider application window for better visibility
- **Optimized Layout**: BorderLayout structure with timer on left, buttons on right
- **Status Bar**: Displays game information and player names
- **Clear Button Panel**: Separate action buttons (Undo, Restart, Show History, Quit)

## Running the Application

### Prerequisites

- Java 21 or higher
- Maven (for building with `mvn`)
- Stockfish chess engine binary (for Stockfish game mode - optional)
- Install Stockfish from https://stockfishchess.org/download/ and place the binary at `src/main/resources/engines/stockfish.exe` (or update the path used by the app).

### Build

```bash
# Using Maven
mvn clean package

# Or compile manually
javac -d target/classes -cp target/classes src/main/java/com/bopersonal/*.java

# Create JAR
jar cfe target/chess-1.0-SNAPSHOT.jar com.bopersonal.ainchess -C target/classes .
```

### GUI Mode

```bash
java -cp target/classes com.bopersonal.ainchess --gui
# or using JAR
java -jar target/chess-1.0-SNAPSHOT.jar --gui
```

### CLI Mode

```bash
java -cp target/classes com.bopersonal.ainchess
# or using JAR
java -jar target/chess-1.0-SNAPSHOT.jar
```

## How to Play

### GUI Controls

1. **Starting a Game**: 
   - Launch with `--gui` flag
   - Configure your game in the unified setup dialog
   - Check "Remember last settings" to auto-fill on next session

2. **Making Moves**: 
   - Click your piece to select it
   - Click the destination square to move

3. **Special Moves**:
   - **Castling**: Move your king two squares toward a rook (if castling rights available)
   - **Pawn Promotion**: Automatically triggered when a pawn reaches the opposite end
   - **Undo**: Click "Undo" button to revert the last move (logged in history)

4. **Navigation**:
   - **Show History**: View all moves played with coordinates
   - **Restart**: Start the current game over
   - **Quit**: Exit with confirmation (game is automatically saved)

5. **Timer**: 
   - Displays on left side of button panel
   - Shows time remaining for both white (W) and black (B) players
   - Format: "Player1 (W): MM:SS | Player2 (B): MM:SS"

### CLI Controls

1. **Starting a Game**:
   - Choose game type from main menu
   - Configure difficulty/time control based on game type
   - Stockfish level names displayed for selection

2. **Making Moves**: 
   - Enter moves in format: `fromRow fromCol toRow toCol`
   - Example: `2 e 4 e` (moves pawn from e2 to e4)
   - Coordinates: Rows are 1-8, columns are a-h

3. **Special Commands**:
   - `undo` - Revert the last move (logs from/to positions)
   - `history` - Display all moves played with detailed notation
   - `restart` - Start the game over
   - `quit` - Exit the game immediately (no restart prompt)

4. **Pawn Promotion**: 
   - Choose promotion piece: Q (Queen), R (Rook), B (Bishop), N (Knight)

5. **Network Games**:
   - Type `/message` to send chat to opponent
   - Chat is sent immediately without waiting for turn

## Game History

All games are automatically saved to `gameHistory_[timestamp].txt` with:
- Date and time of the game
- Player names and colors
- Complete move notation with coordinates
- Undo operations (logged as "Undo: Piece from X to Y")
- Game result and check positions in error cases

Example log entry:
```
Move 1: White moves Pawn from b2 to b4
Move 2: Black moves Pawn from e7 to e5
[Undo: Pawn from b4 to b2]
[Check! Attacked by: Queen at e4]
```

## Display Features

- **Chessboard**: 8×8 visual board with rank and file labels
- **Timer Display**: Shows remaining time for both white and black players (on left side)
- **Move Information**: Current player, move count, and game status
- **Error Messages**: Clear feedback including:
  - Invalid move reasons
  - Check position (which piece is attacking the king)
  - Illegal move explanations
  - Game end conditions
- **Status Dialog**: Player names and game type displayed at top

## System Requirements

- **Memory**: Minimum 512MB RAM (1GB+ recommended for Stockfish)
- **Screen**: 1024×768 minimum, wider displays recommended (application uses 120% of auto-calculated width)
- **CPU**: Multi-core processor recommended for AI modes and Stockfish
- **Java**: Java 21 LTS or higher

## Version

Current Version: 1.1-SNAPSHOT

### Version 1.1 Updates
- Unified configuration dialog
- Timer feature with multiple presets
- Stockfish engine integration
- Remember-last-settings checkbox
- Checking piece position reporting
- Undo move logging with positions
- Improved GUI layout (20% wider window)
- Timer display positioned on left of buttons
- Proper application exit on quit button
- Stockfish level descriptive names in CLI

## Technical Details

- **Language**: Java 21 LTS
- **Framework**: Java Swing (GUI)
- **AI Engine**: Stockfish integration via UCI protocol
- **Board Representation**: 8x8 2D array with piece objects
- **Architecture**: MVC pattern with separate game logic and UI components
- **Threading**: Timer updates run on background thread with SwingUtilities.invokeLater() synchronization

### Headless Game Engine (GameSession)
A `GameSession` class provides a unified, headless game engine that can be used by both CLI and GUI to ensure consistent move validation and rule enforcement. This class maintains the authoritative board state and validates all moves using the same rule set, preventing discrepancies between different UI implementations.

**Current Status**: CLI and GUI network games currently use independent Board instances, which can lead to desynchronization. Future versions should refactor NetworkedChessGame and NetworkedChessGameGUI to use a shared GameSession instance for all move validation.

## File Structure

```
src/main/java/com/bopersonal/
├── ainchess.java              # Main entry point
├── Board.java                 # Chess board game logic
├── Piece.java                 # Chess piece definitions
├── Player.java                # Player representation
├── GameTimer.java             # Timer functionality
├── TimeControl.java           # Time control presets
├── Difficulty.java            # AI difficulty levels
├── ChessGame.java             # Human vs Human (CLI)
├── ChessGameAI.java           # Human vs AI (CLI)
├── ChessGameNNAI.java         # Human vs NNAI (CLI)
├── ChessGameStockfish.java    # Human vs Stockfish (CLI)
├── ChessGameGUI.java          # Human vs Human (GUI)
├── ChessGameGUIAI.java        # Human vs AI (GUI)
├── ChessGameGUIStockfish.java # Human vs Stockfish (GUI)
├── NetworkedChessGameGUI.java # Network multiplayer (GUI)
├── ChessBoardGUI.java         # Visual chessboard component
├── AI.java                    # Heuristic AI engine
├── NeuralNetworkAI.java       # Neural network AI
├── SimpleNeuralNetwork.java   # Neural network implementation
├── NeuralNetworkTrainer.java  # AI training framework
├── StockfishEngine.java       # Stockfish UCI interface
├── NetworkServer.java         # Network server
├── NetworkClient.java         # Network client
├── MoveResult.java            # Move validation result
└── MoveState.java             # Game state snapshot
```

## Future Enhancements

- Persistent settings storage across sessions (beyond current session)
- Game ratings and statistics tracking
- Opening book integration for AI
- Save/load game positions mid-game
- Multi-language support
- Sound effects and visual themes
- Endgame tablebases
- Game analysis and evaluation features

## Known Limitations

- Stockfish integration requires separate binary installation
- Network games only support local area networks
- Web-based play not currently supported
- No graphical theme customization
- **Network Game Architecture**: CLI and GUI network games currently maintain independent Board instances, which can theoretically lead to desynchronization if moves are processed out of order or if validation logic diverges. A future refactor should use a shared GameSession for all move validation (foundation class created but not yet integrated)

## Troubleshooting

### Application doesn't exit when quit is clicked
- Ensure you're running version 1.1 or higher with System.exit(0) implementation

### Timer not appearing in GUI
- Verify a time control other than "Unlimited" is selected
- Timer only displays when finite time is configured

### Stockfish not found
- Ensure Stockfish binary is installed on your system
- Check that StockfishEngine.java can locate the executable

## Credits

- Chess piece designs: Unicode chess symbols
- Stockfish engine: https://stockfishchess.org/
- Neural Network AI: Built-in machine learning implementation

## License

This project is provided for educational and personal use.

## Contact & Support

For issues, improvements, or feature requests, please refer to the git repository.
