package se.yrgo.scamino.game.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import se.yrgo.scamino.game.model.Game;
import se.yrgo.scamino.game.repository.GameRepository;

import java.math.BigDecimal;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedGames(GameRepository gameRepository) {
        return args -> {
            gameRepository.findByNameIgnoreCase("COIN_FLIP").orElseGet(() ->
                    gameRepository.save(Game.builder()
                            .name("COIN_FLIP")
                            .description("Singla slant – vinn dubbla insatsen.")
                            .minBet(new BigDecimal("1.00"))
                            .maxBet(new BigDecimal("100000.00"))
                            .payoutMultiplier(new BigDecimal("2.00"))
                            .build())
            );
        };
    }
}