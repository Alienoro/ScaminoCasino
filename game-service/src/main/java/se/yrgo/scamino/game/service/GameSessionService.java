package se.yrgo.scamino.game.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import se.yrgo.scamino.game.dto.GameSessionResponse;
import se.yrgo.scamino.game.dto.PlayGameRequest;
import se.yrgo.scamino.game.model.Game;
import se.yrgo.scamino.game.model.GameSession;
import se.yrgo.scamino.game.model.SessionStatus;
import se.yrgo.scamino.game.repository.GameSessionRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class GameSessionService {

    private final GameSessionRepository sessionRepository;
    private final GameService gameService;

    @Transactional
    public GameSessionResponse playRound(PlayGameRequest request) {
        Game game = gameService.findGameOrThrow(request.gameId());

        if (request.betAmount().compareTo(game.getMinBet()) < 0
                || request.betAmount().compareTo(game.getMaxBet()) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Insatsen måste vara mellan " + game.getMinBet() + " och " + game.getMaxBet()
            );
        }

        boolean isWin = ThreadLocalRandom.current().nextInt(100) < 45;
        BigDecimal payout = isWin
                ? request.betAmount().multiply(game.getPayoutMultiplier())
                : BigDecimal.ZERO;


        GameSession session = GameSession.builder()
                .userId(request.userId())
                .game(game)
                .betAmount(request.betAmount())
                .payoutAmount(payout)
                .status(isWin ? SessionStatus.WON : SessionStatus.LOST)
                .resultDetails(isWin ? "Vinst i " + game.getName() : "Förlust i " + game.getName())
                .playedAt(LocalDateTime.now())
                .build();

        return GameSessionResponse.from(sessionRepository.save(session));
    }

    @Transactional(readOnly = true)
    public List<GameSessionResponse> getAllSessions() {
        return sessionRepository.findAll()
                .stream()
                .map(GameSessionResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<GameSessionResponse> getSessionsByUser(Long userId) {
        return sessionRepository.findByUserId(userId)
                .stream()
                .map(GameSessionResponse::from)
                .toList();
    }
}