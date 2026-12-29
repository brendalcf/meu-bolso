package com.brendalcf.meu_bolso.dto;

import com.brendalcf.meu_bolso.entity.Transaction.PaymentMethod;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public final class BudgetDtos {

    private BudgetDtos() {
    }

    public record BudgetRequest(
        @NotNull @PositiveOrZero
        @Digits(integer = 12, fraction = 2)
        BigDecimal monthlyIncome,

        @NotNull @PositiveOrZero
        @Digits(integer = 12, fraction = 2)
        BigDecimal reservedAmount
    ) {
    }

    public record CategoryLimitRequest(
        @NotNull @PositiveOrZero
        @Digits(integer = 12, fraction = 2)
        BigDecimal limitAmount
    ) {
    }

    public record CategorySummary(
        Long categoryId,
        String name,
        String color,
        BigDecimal spent,
        BigDecimal limit,
        BigDecimal remaining,
        BigDecimal percentage
    ) {
    }

    public record DashboardResponse(
        String month,
        BigDecimal monthlyIncome,
        BigDecimal extraIncome,
        BigDecimal totalIncome,
        BigDecimal totalExpenses,
        BigDecimal remaining,
        BigDecimal reservedAmount,
        BigDecimal pendingExpenses,
        BigDecimal freeAmount,
        BigDecimal dailyAvailable,
        BigDecimal usedPercentage,
        int daysRemaining,
        Map<PaymentMethod, BigDecimal> expensesByPaymentMethod,
        List<CategorySummary> categories
    ) {
    }
}
