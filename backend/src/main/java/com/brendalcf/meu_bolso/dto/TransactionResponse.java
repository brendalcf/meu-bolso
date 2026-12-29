package com.brendalcf.meu_bolso.dto;

import com.brendalcf.meu_bolso.entity.Transaction.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionResponse(
    Long id,
    Long categoryId,
    Long cardId,
    String description,
    BigDecimal amount,
    Type type,
    PaymentMethod paymentMethod,
    LocalDate transactionDate,
    LocalDate dueDate,
    Status status
) {
}
