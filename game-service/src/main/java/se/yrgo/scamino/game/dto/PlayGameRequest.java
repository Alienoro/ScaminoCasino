package se.yrgo.scamino.game.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record PlayGameRequest(
        @NotNull Long userId,
        @NotNull Long gameId,
        @NotNull @DecimalMin("1.0") BigDecimal betAmount
) {}