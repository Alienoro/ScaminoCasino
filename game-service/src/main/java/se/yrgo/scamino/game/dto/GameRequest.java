package se.yrgo.scamino.game.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record GameRequest(
        @NotBlank String name,
        @NotBlank String description,
        @NotNull @DecimalMin("1.0") BigDecimal minBet,
        @NotNull @DecimalMin("1.0") BigDecimal maxBet,
        @NotNull @DecimalMin("1.1") BigDecimal payoutMultiplier
) {}