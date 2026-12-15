package se.yrgo.scamino.game.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import se.yrgo.scamino.game.client.TransactionClient;
import se.yrgo.scamino.game.client.UserClient;
import se.yrgo.scamino.game.dto.GameSessionResponse;
import se.yrgo.scamino.game.dto.PlayGameRequest;
import se.yrgo.scamino.game.model.Game;
import se.yrgo.scamino.game.model.GameSession;
import se.yrgo.scamino.game.model.SessionStatus;
import se.yrgo.scamino.game.repository.GameRepository;
import se.yrgo.scamino.game.repository.GameSessionRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class GameSessionService {

    private final GameRepository gameRepository;
    private final GameSessionRepository sessionRepository;
    private final UserClient userClient;
    private final TransactionClient transactionClient;

    public GameSessionService(
            GameRepository gameRepository,
            GameSessionRepository sessionRepository,
            UserClient userClient,
            TransactionClient transactionClient
    ) {
        this.gameRepository = gameRepository;
        this.sessionRepository = sessionRepository;
        this.userClient = userClient;
        this.transactionClient = transactionClient;
    }

    public List<GameSessionResponse> getAllSessions() {
        return sessionRepository.findAll().stream()
                .map(GameSessionResponse::from)
                .toList();
    }
    public List<GameSessionResponse> getSessionsByUser(Long userId) {
        return sessionRepository.findByUserId(userId).stream()
                .map(GameSessionResponse::from)
                .toList();
    }

    public GameSessionResponse getSessionById(Long id) {
        GameSession session = sessionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Spelomgången hittades inte"));
        return GameSessionResponse.from(session);
    }

    @Transactional
    public GameSessionResponse playRound(PlayGameRequest request) {
        if (request.betAmount() == null || request.betAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insatsen måste vara större än 0");
        }

        Game game = gameRepository.findById(request.gameId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Spelet hittades inte"));

        if (game.getMinBet() != null && request.betAmount().compareTo(game.getMinBet()) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insatsen är under minsta tillåtna insats");
        }
        if (game.getMaxBet() != null && request.betAmount().compareTo(game.getMaxBet()) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insatsen överstiger högsta tillåtna insats");
        }

        // 1. Verifiera användaren mot user-service
        boolean userExists;
        try {
            userExists = userClient.userExists(request.userId());
        } catch (RestClientException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Kunde inte nå user-service");
        }

        if (!userExists) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Användaren finns inte");
        }

        // 2. Spara session så vi får ett gameSessionId till transaction-service
        GameSession session = sessionRepository.save(
                GameSession.builder()
                        .userId(request.userId())
                        .game(game)
                        .betAmount(request.betAmount())
                        .payoutAmount(BigDecimal.ZERO)
                        .status(SessionStatus.LOST)
                        .resultDetails("Pågående runda")
                        .playedAt(LocalDateTime.now())
                        .build()
        );

        // 3. Dra insatsen (BET) i transaction-service
        try {
            transactionClient.createTransaction(
                    request.userId(),
                    "BET",
                    request.betAmount(),
                    session.getId(),
                    "Insats i " + game.getName()
            );
        } catch (HttpClientErrorException ex) {
            sessionRepository.delete(session);
            throw new ResponseStatusException(
                    ex.getStatusCode(),
                    "Transaktionen nekades av transaction-service (t.ex. otillräckligt saldo)"
            );
        } catch (RestClientException ex) {
            sessionRepository.delete(session);
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Kunde inte nå transaction-service");
        }

        // 4. Avgör rundan och räkna ut vinst
        GameOutcome outcome = rollOutcome(game);
        BigDecimal payout = outcome.won()
                ? request.betAmount().multiply(game.getPayoutMultiplier())
                : BigDecimal.ZERO;

        session.setStatus(outcome.won() ? SessionStatus.WON : SessionStatus.LOST);
        session.setPayoutAmount(payout);
        session.setResultDetails(outcome.details());
        GameSession savedSession = sessionRepository.save(session);

        // 5. Betala ut vinst (WIN) vid vinst
        if (outcome.won() && payout.compareTo(BigDecimal.ZERO) > 0) {
            try {
                transactionClient.createTransaction(
                        request.userId(),
                        "WIN",
                        payout,
                        savedSession.getId(),
                        "Vinst i " + game.getName()
                );
            } catch (RestClientException ex) {
                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "Rundan vanns men vinstutbetalningen misslyckades i transaction-service"
                );
            }
        }

        return GameSessionResponse.from(savedSession);
    }

    private GameOutcome rollOutcome(Game game) {
        if ("DICE_ROLL".equalsIgnoreCase(game.getName())) {
            int roll = ThreadLocalRandom.current().nextInt(1, 7);
            boolean won = roll >= 5;
            String details = won
                    ? "Tärningen visade " + roll + " – VINST!"
                    : "Tärningen visade " + roll + " – Förlust";
            return new GameOutcome(won, details);
        }

        boolean won = ThreadLocalRandom.current().nextInt(100) < 40;
        String details = won
                ? "Vinst i " + game.getName()
                : "Förlust i " + game.getName();
        return new GameOutcome(won, details);
    }

    private record GameOutcome(boolean won, String details) {}
}