package com.bopersonal.server.api;

public record ActiveGameSummary(
    String gameId,
    String whitePlayerId,
    String whitePlayerName,
    String blackPlayerId,
    String blackPlayerName,
    String startedAt
) {
}
