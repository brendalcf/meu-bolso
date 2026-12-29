package com.brendalcf.meu_bolso.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public final class WalletDtos {

    private WalletDtos() {}

    public record CardRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Pattern(regexp = "^[0-9]{4}$") String lastFour,
        @NotNull @Min(1) @Max(31) Short closingDay,
        @NotNull @Min(1) @Max(31) Short dueDay
    ) {}

    public record CardResponse(
        Long id,
        String name,
        String lastFour,
        short closingDay,
        short dueDay,
        LocalDate cycleStart,
        LocalDate closingDate,
        LocalDate dueDate,
        BigDecimal currentInvoice
    ) {}

    public record ReminderResponse(
        String type,
        String title,
        LocalDate date,
        BigDecimal amount,
        long daysRemaining,
        Long transactionId,
        Long cardId
    ) {}
}
