package com.bopersonal.server.cli;

import com.bopersonal.server.api.ActiveGameSummary;
import com.bopersonal.server.api.LeaderboardResponse;
import com.bopersonal.server.api.PlayerSummary;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

public class LeaderboardCli {
    private static final String DEFAULT_BASE_URL = "http://localhost:8080";
    private static final int DEFAULT_INTERVAL_SECONDS = 2;
    private static final ObjectMapper MAPPER = new ObjectMapper();

    public static void main(String[] args) throws IOException, InterruptedException {
        String baseUrl = args.length > 0 ? args[0] : DEFAULT_BASE_URL;
        int intervalSeconds = parseInterval(args);

        HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

        while (true) {
            LeaderboardResponse leaderboard = fetchLeaderboard(client, baseUrl);
            render(leaderboard, baseUrl);
            Thread.sleep(Duration.ofSeconds(intervalSeconds));
        }
    }

    private static int parseInterval(String[] args) {
        if (args.length < 2) {
            return DEFAULT_INTERVAL_SECONDS;
        }
        try {
            int interval = Integer.parseInt(args[1]);
            return interval > 0 ? interval : DEFAULT_INTERVAL_SECONDS;
        } catch (NumberFormatException e) {
            return DEFAULT_INTERVAL_SECONDS;
        }
    }

    private static LeaderboardResponse fetchLeaderboard(HttpClient client, String baseUrl)
        throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(baseUrl + "/api/leaderboard"))
            .timeout(Duration.ofSeconds(5))
            .GET()
            .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("Leaderboard request failed: " + response.statusCode());
        }
        return MAPPER.readValue(response.body(), LeaderboardResponse.class);
    }

    private static void render(LeaderboardResponse leaderboard, String baseUrl) {
        clearScreen();
        System.out.println("Live Leaderboard");
        System.out.println("Endpoint: " + baseUrl + "/api/leaderboard");
        System.out.println("Generated: " + leaderboard.generatedAt());
        System.out.println();

        List<PlayerSummary> players = leaderboard.players();
        if (players.isEmpty()) {
            System.out.println("No players registered.");
        } else {
            System.out.printf("%-4s %-22s %5s %5s %5s %-10s%n", "#", "Player", "W", "L", "D", "Status");
            int rank = 1;
            for (PlayerSummary player : players) {
                System.out.printf(
                    "%-4d %-22s %5d %5d %5d %-10s%n",
                    rank,
                    trimName(player.name(), 22),
                    player.wins(),
                    player.losses(),
                    player.draws(),
                    player.status()
                );
                rank++;
            }
        }

        System.out.println();
        List<ActiveGameSummary> activeGames = leaderboard.activeGames();
        if (activeGames.isEmpty()) {
            System.out.println("No active games.");
        } else {
            System.out.println("Active Games:");
            for (ActiveGameSummary game : activeGames) {
                System.out.println(
                    "- " + game.gameId() + ": "
                        + game.whitePlayerName() + " (White) vs "
                        + game.blackPlayerName() + " (Black)"
                        + " since " + game.startedAt()
                );
            }
        }
    }

    private static String trimName(String name, int maxLength) {
        if (name == null) {
            return "Unknown";
        }
        if (name.length() <= maxLength) {
            return name;
        }
        return name.substring(0, Math.max(0, maxLength - 3)) + "...";
    }

    private static void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }
}
