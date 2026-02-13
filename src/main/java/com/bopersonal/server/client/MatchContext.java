package com.bopersonal.server.client;

public class MatchContext {
    private final MatchmakingClient client;
    private final String gameId;
    private final String localPlayerId;
    private final String opponentPlayerId;

    public MatchContext(MatchmakingClient client, String gameId, String localPlayerId, String opponentPlayerId) {
        this.client = client;
        this.gameId = gameId;
        this.localPlayerId = localPlayerId;
        this.opponentPlayerId = opponentPlayerId;
    }

    public String getGameId() {
        return gameId;
    }

    public void reportLocalWin() throws Exception {
        client.reportResult(gameId, localPlayerId, false);
    }

    public void reportOpponentWin() throws Exception {
        client.reportResult(gameId, opponentPlayerId, false);
    }

    public void reportDraw() throws Exception {
        client.reportResult(gameId, null, true);
    }
}
