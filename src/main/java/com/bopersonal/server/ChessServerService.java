package com.bopersonal.server;

import com.bopersonal.server.api.ActiveGameSummary;
import com.bopersonal.server.api.JoinQueueRequest;
import com.bopersonal.server.api.JoinQueueResponse;
import com.bopersonal.server.api.LeaderboardResponse;
import com.bopersonal.server.api.PlayerSummary;
import com.bopersonal.server.api.RegisterRequest;
import com.bopersonal.server.api.RegisterResponse;
import com.bopersonal.server.api.ReportResultRequest;
import com.bopersonal.server.api.ReportResultResponse;
import com.bopersonal.server.model.GameRecord;
import com.bopersonal.server.model.GameStatus;
import com.bopersonal.server.model.PlayerRecord;
import com.bopersonal.server.model.PlayerStatus;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantLock;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ChessServerService {
    private static final String COLOR_WHITE = "White";
    private static final String COLOR_BLACK = "Black";

    private final Map<String, PlayerRecord> players = new ConcurrentHashMap<>();
    private final Map<String, GameRecord> games = new ConcurrentHashMap<>();
    private final Queue<String> waitingQueue = new ConcurrentLinkedQueue<>();
    private final Set<String> waitingSet = ConcurrentHashMap.newKeySet();
    private final AtomicLong playerSequence = new AtomicLong(1);
    private final AtomicLong gameSequence = new AtomicLong(1);
    private final ReentrantLock matchmakingLock = new ReentrantLock();

    public RegisterResponse register(RegisterRequest request) {
        if (request == null || request.name() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Player name is required.");
        }
        String name = request.name().trim();
        if (name.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Player name is required.");
        }

        String id = "P" + playerSequence.getAndIncrement();
        PlayerRecord player = new PlayerRecord(id, name, Instant.now());
        players.put(id, player);
        return new RegisterResponse(id, name);
    }

    public JoinQueueResponse joinQueue(JoinQueueRequest request) {
        if (request == null || request.playerId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Player id is required.");
        }

        PlayerRecord player = getPlayer(request.playerId().trim());
        if (player.getStatus() == PlayerStatus.PLAYING) {
            return playingResponse(player);
        }
        if (player.getStatus() == PlayerStatus.WAITING) {
            return new JoinQueueResponse("WAITING", null, null, null, null);
        }

        matchmakingLock.lock();
        try {
            if (player.getStatus() == PlayerStatus.PLAYING) {
                return playingResponse(player);
            }
            if (player.getStatus() == PlayerStatus.WAITING) {
                return new JoinQueueResponse("WAITING", null, null, null, null);
            }

            PlayerRecord opponent = pollNextWaitingOpponent();
            if (opponent == null) {
                player.setStatus(PlayerStatus.WAITING);
                if (waitingSet.add(player.getId())) {
                    waitingQueue.add(player.getId());
                }
                return new JoinQueueResponse("WAITING", null, null, null, null);
            }

            boolean playerIsWhite = ThreadLocalRandom.current().nextBoolean();
            String whiteId = playerIsWhite ? player.getId() : opponent.getId();
            String blackId = playerIsWhite ? opponent.getId() : player.getId();
            String gameId = "G" + gameSequence.getAndIncrement();

            GameRecord game = new GameRecord(gameId, whiteId, blackId, Instant.now());
            games.put(gameId, game);

            player.setStatus(PlayerStatus.PLAYING);
            player.setActiveGameId(gameId);
            opponent.setStatus(PlayerStatus.PLAYING);
            opponent.setActiveGameId(gameId);

            String color = playerIsWhite ? COLOR_WHITE : COLOR_BLACK;
            return new JoinQueueResponse(
                "PAIRED",
                gameId,
                color,
                opponent.getId(),
                opponent.getName()
            );
        } finally {
            matchmakingLock.unlock();
        }
    }

    public ReportResultResponse reportResult(ReportResultRequest request) {
        if (request == null || request.gameId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Game id is required.");
        }

        GameRecord game = getGame(request.gameId().trim());
        if (game.getStatus() != GameStatus.ACTIVE) {
            return new ReportResultResponse(game.getId(), game.getStatus().name());
        }

        boolean draw = request.draw();
        String winnerId = request.winnerPlayerId();
        if (draw && winnerId != null && !winnerId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Draw cannot include a winner.");
        }
        if (!draw && (winnerId == null || winnerId.isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Winner id is required.");
        }

        PlayerRecord white = getPlayer(game.getWhitePlayerId());
        PlayerRecord black = getPlayer(game.getBlackPlayerId());

        if (draw) {
            white.recordDraw();
            black.recordDraw();
            game.finishDraw(Instant.now());
        } else {
            String winner = winnerId.trim();
            if (!game.hasPlayer(winner)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Winner is not in game.");
            }
            PlayerRecord winnerPlayer = winner.equals(white.getId()) ? white : black;
            PlayerRecord loserPlayer = winner.equals(white.getId()) ? black : white;
            winnerPlayer.recordWin();
            loserPlayer.recordLoss();
            game.finishWin(winner, Instant.now());
        }

        white.setStatus(PlayerStatus.REGISTERED);
        white.setActiveGameId(null);
        black.setStatus(PlayerStatus.REGISTERED);
        black.setActiveGameId(null);

        return new ReportResultResponse(game.getId(), game.getStatus().name());
    }

    public LeaderboardResponse getLeaderboard() {
        List<PlayerSummary> playerSummaries = new ArrayList<>();
        for (PlayerRecord player : players.values()) {
            playerSummaries.add(new PlayerSummary(
                player.getId(),
                player.getName(),
                player.getWins(),
                player.getLosses(),
                player.getDraws(),
                player.getStatus().name()
            ));
        }

        playerSummaries.sort(
            Comparator.comparingInt(PlayerSummary::wins)
                .reversed()
                .thenComparingInt(PlayerSummary::draws)
                .reversed()
                .thenComparingInt(PlayerSummary::losses)
                .thenComparing(PlayerSummary::name)
        );

        List<ActiveGameSummary> activeGames = new ArrayList<>();
        for (GameRecord game : games.values()) {
            if (game.getStatus() == GameStatus.ACTIVE) {
                PlayerRecord white = players.get(game.getWhitePlayerId());
                PlayerRecord black = players.get(game.getBlackPlayerId());
                activeGames.add(new ActiveGameSummary(
                    game.getId(),
                    game.getWhitePlayerId(),
                    white == null ? "Unknown" : white.getName(),
                    game.getBlackPlayerId(),
                    black == null ? "Unknown" : black.getName(),
                    game.getStartedAt().toString()
                ));
            }
        }

        return new LeaderboardResponse(
            Instant.now().toString(),
            List.copyOf(playerSummaries),
            List.copyOf(activeGames)
        );
    }

    private PlayerRecord pollNextWaitingOpponent() {
        PlayerRecord opponent = null;
        while (!waitingQueue.isEmpty()) {
            String opponentId = waitingQueue.poll();
            if (opponentId == null) {
                break;
            }
            waitingSet.remove(opponentId);
            opponent = players.get(opponentId);
            if (opponent != null && opponent.getStatus() == PlayerStatus.WAITING) {
                return opponent;
            }
        }
        return null;
    }

    private JoinQueueResponse playingResponse(PlayerRecord player) {
        String gameId = player.getActiveGameId();
        if (gameId == null) {
            return new JoinQueueResponse("PLAYING", null, null, null, null);
        }
        GameRecord game = games.get(gameId);
        if (game == null) {
            return new JoinQueueResponse("PLAYING", gameId, null, null, null);
        }
        String color = game.getColorForPlayer(player.getId());
        String opponentId = game.getOpponentId(player.getId());
        String opponentName = null;
        if (opponentId != null) {
            PlayerRecord opponent = players.get(opponentId);
            opponentName = opponent == null ? null : opponent.getName();
        }
        return new JoinQueueResponse("PLAYING", gameId, color, opponentId, opponentName);
    }

    private PlayerRecord getPlayer(String playerId) {
        if (playerId == null || playerId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Player id is required.");
        }
        PlayerRecord player = players.get(playerId);
        if (player == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Player not found.");
        }
        return player;
    }

    private GameRecord getGame(String gameId) {
        if (gameId == null || gameId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Game id is required.");
        }
        GameRecord game = games.get(gameId);
        if (game == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Game not found.");
        }
        return game;
    }
}
