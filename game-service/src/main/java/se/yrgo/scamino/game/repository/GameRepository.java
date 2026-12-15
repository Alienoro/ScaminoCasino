package se.yrgo.scamino.game.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.yrgo.scamino.game.model.Game;

import java.util.Optional;

public interface GameRepository extends JpaRepository<Game, Long> {
    Optional<Game> findByNameIgnoreCase(String name);
}