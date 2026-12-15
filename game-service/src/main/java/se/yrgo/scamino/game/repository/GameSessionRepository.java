package se.yrgo.scamino.game.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.yrgo.scamino.game.model.GameSession;

import java.util.List;

public interface GameSessionRepository extends JpaRepository<GameSession, Long> {
    List<GameSession> findByUserId(Long userId);
    List<GameSession> findByGameId(Long gameId);
}