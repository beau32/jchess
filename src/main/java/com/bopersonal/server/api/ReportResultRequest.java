package com.bopersonal.server.api;

public record ReportResultRequest(String gameId, String winnerPlayerId, boolean draw) {
}
