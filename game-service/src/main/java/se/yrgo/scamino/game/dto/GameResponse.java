package se.yrgo.scamino.game.dto;

import se.yrgo.scamino.game.model.Game;

import java.math.BigDecimal;
import java.util.List;

public record GameResponse(
        Long id,
        String name,
        String description,
        BigDecimal minBet,
        BigDecimal maxBet,
        BigDecimal payoutMultiplier,
        List<GameSessionResponse> sessions
) {
    public static GameResponse from(Game game) {
        List<GameSessionResponse> sessionDtos = game.getSessions()
                .stream()
                .map(GameSessionResponse::from)
                .toList();

        return new GameResponse(
                game.getId(),
                game.getName(),
                game.getDescription(),
                game.getMinBet(),
                game.getMaxBet(),
                game.getPayoutMultiplier(),
                sessionDtos
        );
    }
}