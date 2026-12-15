package se.yrgo.scamino.game.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

@Component
public class TransactionClient {

    private final RestClient restClient;

    public TransactionClient(@Value("${services.transaction.url}") String baseUrl) {
        this.restClient = RestClient.create(baseUrl);
    }

    public record TransactionRequest(
            Long userId,
            String type,
            BigDecimal amount,
            Long gameSessionId,
            String description
    ) {}

    public void createTransaction(Long userId, String type, BigDecimal amount, Long gameSessionId, String description) {
        restClient.post()
                .uri("/api/transactions")
                .body(new TransactionRequest(userId, type, amount, gameSessionId, description))
                .retrieve()
                .toBodilessEntity();
    }
}