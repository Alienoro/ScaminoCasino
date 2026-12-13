package se.yrgo.transaction.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import se.yrgo.transaction.model.TransactionType;

import java.math.BigDecimal;

public record TransactionRequest(
        @NotNull(message = "userId krävs")
        Long userId,

        @NotNull(message = "type krävs (DEPOSIT, WITHDRAWAL, BET, WIN)")
        TransactionType type,

        @NotNull(message = "amount krävs")
        @DecimalMin(value = "0.01", message = "Beloppet måste vara större än 0")
        BigDecimal amount,

        Long gameSessionId,
        String description
) {}
