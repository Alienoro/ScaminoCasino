package se.yrgo.transaction.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CreateWalletRequest(
        @NotNull(message = "userId får inte vara null")
        Long userId,
        BigDecimal initialBalance,
        String currency
) {}
