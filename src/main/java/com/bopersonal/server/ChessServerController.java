package com.bopersonal.server;

import com.bopersonal.server.api.JoinQueueRequest;
import com.bopersonal.server.api.JoinQueueResponse;
import com.bopersonal.server.api.LeaderboardResponse;
import com.bopersonal.server.api.RegisterRequest;
import com.bopersonal.server.api.RegisterResponse;
import com.bopersonal.server.api.ReportResultRequest;
import com.bopersonal.server.api.ReportResultResponse;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ChessServerController {
    private final ChessServerService service;

    public ChessServerController(ChessServerService service) {
        this.service = service;
    }

    @PostMapping("/players/register")
    public RegisterResponse register(@RequestBody RegisterRequest request) {
        return service.register(request);
    }

    @PostMapping("/queue/join")
    public JoinQueueResponse joinQueue(@RequestBody JoinQueueRequest request) {
        return service.joinQueue(request);
    }

    @PostMapping("/games/result")
    public ReportResultResponse reportResult(@RequestBody ReportResultRequest request) {
        return service.reportResult(request);
    }

    @GetMapping("/leaderboard")
    public LeaderboardResponse leaderboard() {
        return service.getLeaderboard();
    }
}
