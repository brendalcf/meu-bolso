package com.brendalcf.meu_bolso.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class GoalDtos {

    private GoalDtos() {}

    public record GoalRequest(
        @NotBlank @Size(max = 100)
        String name,

        @NotNull @DecimalMin("0.01")
        @Digits(integer = 12, fraction = 2)
        BigDecimal targetAmount,

        @NotNull @PositiveOrZero
        @Digits(integer = 12, fraction = 2)
        BigDecimal savedAmount,

        LocalDate targetDate
    ) {}

    public record GoalResponse(
        Long id,
        String name,
        BigDecimal targetAmount,
        BigDecimal savedAmount,
        BigDecimal remainingAmount,
        BigDecimal percentage,
        LocalDate targetDate,
        boolean completed
    ) {}
}
