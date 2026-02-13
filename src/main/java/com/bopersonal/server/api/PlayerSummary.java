package com.bopersonal.server.api;

public record PlayerSummary(
    String playerId,
    String name,
    int wins,
    int losses,
    int draws,
    String status
) {
}
