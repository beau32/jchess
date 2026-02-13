package com.bopersonal.server.client;

import com.bopersonal.server.api.JoinQueueRequest;
import com.bopersonal.server.api.JoinQueueResponse;
import com.bopersonal.server.api.RegisterRequest;
import com.bopersonal.server.api.RegisterResponse;
import com.bopersonal.server.api.ReportResultRequest;
import com.bopersonal.server.api.ReportResultResponse;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class MatchmakingClient {
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private final HttpClient client;
    private final String baseUrl;

    public MatchmakingClient(String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    }

    public RegisterResponse register(String name) throws IOException, InterruptedException {
        RegisterRequest payload = new RegisterRequest(name);
        String body = MAPPER.writeValueAsString(payload);
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(baseUrl + "/api/players/register"))
            .timeout(Duration.ofSeconds(5))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(body))
            .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        requireOk(response);
        return MAPPER.readValue(response.body(), RegisterResponse.class);
    }

    public JoinQueueResponse joinQueue(String playerId) throws IOException, InterruptedException {
        JoinQueueRequest payload = new JoinQueueRequest(playerId);
        String body = MAPPER.writeValueAsString(payload);
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(baseUrl + "/api/queue/join"))
            .timeout(Duration.ofSeconds(5))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(body))
            .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        requireOk(response);
        return MAPPER.readValue(response.body(), JoinQueueResponse.class);
    }

    public ReportResultResponse reportResult(String gameId, String winnerPlayerId, boolean draw)
        throws IOException, InterruptedException {
        ReportResultRequest payload = new ReportResultRequest(gameId, winnerPlayerId, draw);
        String body = MAPPER.writeValueAsString(payload);
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(baseUrl + "/api/games/result"))
            .timeout(Duration.ofSeconds(5))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(body))
            .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        requireOk(response);
        return MAPPER.readValue(response.body(), ReportResultResponse.class);
    }

    private void requireOk(HttpResponse<String> response) throws IOException {
        if (response.statusCode() != 200) {
            throw new IOException("Server request failed: " + response.statusCode() + " " + response.body());
        }
    }
}
