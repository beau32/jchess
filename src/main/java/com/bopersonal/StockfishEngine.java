package com.bopersonal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public class StockfishEngine implements AutoCloseable {
    private final Difficulty difficulty;
    private final int depth;
    private Process process;
    private BufferedReader reader;
    private BufferedWriter writer;

    public StockfishEngine(Difficulty difficulty) throws IOException {
        this(difficulty, null);
    }

    public StockfishEngine(Difficulty difficulty, String enginePath) throws IOException {
        this.difficulty = difficulty == null ? Difficulty.MEDIUM : difficulty;
        this.depth = depthForDifficulty(this.difficulty);
        String resolvedPath = enginePath != null ? enginePath : resolveEnginePath();
        if (resolvedPath == null) {
            throw new IOException("Stockfish executable not found. Provide a valid path or include it in resources.");
        }
        startEngine(resolvedPath);
    }

    private void startEngine(String enginePath) throws IOException {
        ProcessBuilder builder = new ProcessBuilder(enginePath);
        builder.redirectErrorStream(true);
        process = builder.start();
        reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
        writer = new BufferedWriter(new OutputStreamWriter(process.getOutputStream()));

        sendCommand("uci");
        waitForToken("uciok");

        int skill = skillForDifficulty(difficulty);
        sendCommand("setoption name Skill Level value " + skill);

        sendCommand("isready");
        waitForToken("readyok");
    }

    public void newGame() {
        try {
            sendCommand("ucinewgame");
            sendCommand("isready");
            waitForToken("readyok");
        } catch (IOException e) {
            // Ignore and allow caller to handle move failure
        }
    }

    public String getBestMove(String fen) throws IOException {
        sendCommand("position fen " + fen);
        sendCommand("go depth " + depth);

        String line;
        while ((line = reader.readLine()) != null) {
            if (line.startsWith("bestmove")) {
                String[] parts = line.split(" ");
                if (parts.length < 2 || parts[1].equals("(none)")) {
                    return null;
                }
                return parts[1];
            }
        }
        return null;
    }

    private void sendCommand(String command) throws IOException {
        writer.write(command);
        writer.newLine();
        writer.flush();
    }

    private void waitForToken(String token) throws IOException {
        String line;
        while ((line = reader.readLine()) != null) {
            if (line.startsWith(token)) {
                return;
            }
        }
    }

    private int skillForDifficulty(Difficulty difficulty) {
        switch (difficulty) {
            case EASY:
                return 5;
            case HARD:
                return 20;
            case STOCKFISH_LEVEL_1:
                return 2;
            case STOCKFISH_LEVEL_2:
                return 5;
            case STOCKFISH_LEVEL_3:
                return 8;
            case STOCKFISH_LEVEL_4:
                return 11;
            case STOCKFISH_LEVEL_5:
                return 14;
            case STOCKFISH_LEVEL_6:
                return 17;
            case STOCKFISH_LEVEL_7:
                return 19;
            case STOCKFISH_LEVEL_8:
                return 20;
            case MEDIUM:
            default:
                return 10;
        }
    }

    private int depthForDifficulty(Difficulty difficulty) {
        switch (difficulty) {
            case EASY:
                return 6;
            case HARD:
                return 15;
            case STOCKFISH_LEVEL_1:
                return 4;
            case STOCKFISH_LEVEL_2:
                return 6;
            case STOCKFISH_LEVEL_3:
                return 8;
            case STOCKFISH_LEVEL_4:
                return 10;
            case STOCKFISH_LEVEL_5:
                return 12;
            case STOCKFISH_LEVEL_6:
                return 14;
            case STOCKFISH_LEVEL_7:
                return 15;
            case STOCKFISH_LEVEL_8:
                return 20;
            case MEDIUM:
            default:
                return 10;
        }
    }

    private String resolveEnginePath() {
        Path stockfishFolder = Paths.get("stockfish", "stockfish-windows-x86-64-avx2.exe");
        if (Files.exists(stockfishFolder)) {
            return stockfishFolder.toAbsolutePath().toString();
        }

        Path resourcesPath = Paths.get("src", "main", "resources", "engines", "stockfish.exe");
        if (Files.exists(resourcesPath)) {
            return resourcesPath.toAbsolutePath().toString();
        }

        Path workingDir = Paths.get("stockfish.exe");
        if (Files.exists(workingDir)) {
            return workingDir.toAbsolutePath().toString();
        }

        try (InputStream in = StockfishEngine.class.getResourceAsStream("/engines/stockfish.exe")) {
            if (in == null) {
                return null;
            }
            Path temp = Files.createTempFile("stockfish-", ".exe");
            Files.copy(in, temp, StandardCopyOption.REPLACE_EXISTING);
            File tempFile = temp.toFile();
            tempFile.setExecutable(true);
            tempFile.deleteOnExit();
            return temp.toAbsolutePath().toString();
        } catch (IOException e) {
            return null;
        }
    }

    @Override
    public void close() {
        try {
            if (writer != null) {
                sendCommand("quit");
            }
        } catch (IOException e) {
            // Ignore
        }
        if (process != null) {
            process.destroy();
        }
    }
}
