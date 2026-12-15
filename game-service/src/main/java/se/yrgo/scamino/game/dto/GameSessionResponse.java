package se.yrgo.scamino.game.dto;

import se.yrgo.scamino.game.model.GameSession;
import se.yrgo.scamino.game.model.SessionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record GameSessionResponse(
        Long id,
        Long gameId,
        String gameName,
        Long userId,
        BigDecimal betAmount,
        BigDecimal payoutAmount,
        SessionStatus status,
        String resultDetails,
        LocalDateTime playedAt
) {
    public static GameSessionResponse from(GameSession session) {
        return new GameSessionResponse(
                session.getId(),
                session.getGame().getId(),
                session.getGame().getName(),
                session.getUserId(),
                session.getBetAmount(),
                session.getPayoutAmount(),
                session.getStatus(),
                session.getResultDetails(),
                session.getPlayedAt()
        );
    }
}