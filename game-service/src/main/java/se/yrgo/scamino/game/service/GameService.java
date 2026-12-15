package se.yrgo.scamino.game.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import se.yrgo.scamino.game.dto.GameRequest;
import se.yrgo.scamino.game.dto.GameResponse;
import se.yrgo.scamino.game.model.Game;
import se.yrgo.scamino.game.repository.GameRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GameService {

    private final GameRepository gameRepository;

    @Transactional(readOnly = true)
    public List<GameResponse> getAllGames() {
        return gameRepository.findAll()
                .stream()
                .map(GameResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public GameResponse getGameById(Long id) {
        Game game = findGameOrThrow(id);
        return GameResponse.from(game);
    }

    @Transactional
    public GameResponse createGame(GameRequest request) {
        Game game = Game.builder()
                .name(request.name())
                .description(request.description())
                .minBet(request.minBet())
                .maxBet(request.maxBet())
                .payoutMultiplier(request.payoutMultiplier())
                .build();

        return GameResponse.from(gameRepository.save(game));
    }

    @Transactional
    public GameResponse updateGame(Long id, GameRequest request) {
        Game game = findGameOrThrow(id);
        game.setName(request.name());
        game.setDescription(request.description());
        game.setMinBet(request.minBet());
        game.setMaxBet(request.maxBet());
        game.setPayoutMultiplier(request.payoutMultiplier());

        return GameResponse.from(gameRepository.save(game));
    }

    @Transactional
    public void deleteGame(Long id) {
        Game game = findGameOrThrow(id);
        gameRepository.delete(game);
    }

    public Game findGameOrThrow(Long id) {
        return gameRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Spelet med id " + id + " hittades inte"));
    }
}