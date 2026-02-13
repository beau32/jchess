package com.bopersonal.server.model;

import java.time.Instant;

public class GameRecord {
    private final String id;
    private final String whitePlayerId;
    private final String blackPlayerId;
    private final Instant startedAt;
    private volatile Instant endedAt;
    private volatile GameStatus status = GameStatus.ACTIVE;
    private volatile String winnerPlayerId;
    private volatile boolean draw;

    public GameRecord(String id, String whitePlayerId, String blackPlayerId, Instant startedAt) {
        this.id = id;
        this.whitePlayerId = whitePlayerId;
        this.blackPlayerId = blackPlayerId;
        this.startedAt = startedAt;
    }

    public String getId() {
        return id;
    }

    public String getWhitePlayerId() {
        return whitePlayerId;
    }

    public String getBlackPlayerId() {
        return blackPlayerId;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public Instant getEndedAt() {
        return endedAt;
    }

    public GameStatus getStatus() {
        return status;
    }

    public String getWinnerPlayerId() {
        return winnerPlayerId;
    }

    public boolean isDraw() {
        return draw;
    }

    public boolean hasPlayer(String playerId) {
        return whitePlayerId.equals(playerId) || blackPlayerId.equals(playerId);
    }

    public String getOpponentId(String playerId) {
        if (whitePlayerId.equals(playerId)) {
            return blackPlayerId;
        }
        if (blackPlayerId.equals(playerId)) {
            return whitePlayerId;
        }
        return null;
    }

    public String getColorForPlayer(String playerId) {
        if (whitePlayerId.equals(playerId)) {
            return "White";
        }
        if (blackPlayerId.equals(playerId)) {
            return "Black";
        }
        return null;
    }

    public void finishDraw(Instant finishedAt) {
        this.draw = true;
        this.endedAt = finishedAt;
        this.status = GameStatus.FINISHED;
    }

    public void finishWin(String winnerId, Instant finishedAt) {
        this.winnerPlayerId = winnerId;
        this.endedAt = finishedAt;
        this.status = GameStatus.FINISHED;
        this.draw = false;
    }
}
