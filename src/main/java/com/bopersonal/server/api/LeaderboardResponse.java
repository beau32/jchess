package com.bopersonal.server.api;

import java.util.List;

public record LeaderboardResponse(
    String generatedAt,
    List<PlayerSummary> players,
    List<ActiveGameSummary> activeGames
) {
}
