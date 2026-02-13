package com.bopersonal.server.api;

public record JoinQueueResponse(
    String status,
    String gameId,
    String color,
    String opponentId,
    String opponentName
) {
}
