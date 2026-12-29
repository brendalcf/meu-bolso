package com.brendalcf.meu_bolso.dto;

import com.brendalcf.meu_bolso.entity.Transaction.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionRequest(

    @Positive
    Long categoryId,

    @Positive
    Long cardId,

    @NotBlank
    @Size(max = 255)
    String description,

    @NotNull
    @DecimalMin("0.01")
    @Digits(integer = 12, fraction = 2)
    BigDecimal amount,

    @NotNull
    Type type,

    PaymentMethod paymentMethod,

    @NotNull
    LocalDate transactionDate,

    LocalDate dueDate,

    @NotNull
    Status status

) {
}
