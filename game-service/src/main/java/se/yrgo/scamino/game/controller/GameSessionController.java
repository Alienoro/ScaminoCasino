package se.yrgo.scamino.game.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import se.yrgo.scamino.game.dto.GameSessionResponse;
import se.yrgo.scamino.game.dto.PlayGameRequest;
import se.yrgo.scamino.game.service.GameSessionService;

import java.util.List;

@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
public class GameSessionController {

    private final GameSessionService sessionService;

    @PostMapping("/play")
    @ResponseStatus(HttpStatus.CREATED)
    public GameSessionResponse playRound(@Valid @RequestBody PlayGameRequest request) {
        return sessionService.playRound(request);
    }

    @GetMapping
    public List<GameSessionResponse> getAllSessions() {
        return sessionService.getAllSessions();
    }

    @GetMapping("/user/{userId}")
    public List<GameSessionResponse> getSessionsByUser(@PathVariable Long userId) {
        return sessionService.getSessionsByUser(userId);
    }
}