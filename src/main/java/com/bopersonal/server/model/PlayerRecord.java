package com.bopersonal.server.model;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicInteger;

public class PlayerRecord {
    private final String id;
    private final String name;
    private final Instant registeredAt;
    private final AtomicInteger wins = new AtomicInteger();
    private final AtomicInteger losses = new AtomicInteger();
    private final AtomicInteger draws = new AtomicInteger();
    private volatile PlayerStatus status = PlayerStatus.REGISTERED;
    private volatile String activeGameId;

    public PlayerRecord(String id, String name, Instant registeredAt) {
        this.id = id;
        this.name = name;
        this.registeredAt = registeredAt;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Instant getRegisteredAt() {
        return registeredAt;
    }

    public PlayerStatus getStatus() {
        return status;
    }

    public void setStatus(PlayerStatus status) {
        this.status = status;
    }

    public String getActiveGameId() {
        return activeGameId;
    }

    public void setActiveGameId(String activeGameId) {
        this.activeGameId = activeGameId;
    }

    public int getWins() {
        return wins.get();
    }

    public int getLosses() {
        return losses.get();
    }

    public int getDraws() {
        return draws.get();
    }

    public void recordWin() {
        wins.incrementAndGet();
    }

    public void recordLoss() {
        losses.incrementAndGet();
    }

    public void recordDraw() {
        draws.incrementAndGet();
    }
}
