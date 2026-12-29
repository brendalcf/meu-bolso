package com.brendalcf.meu_bolso.service;

import com.brendalcf.meu_bolso.dto.BudgetDtos.*;
import com.brendalcf.meu_bolso.entity.*;
import com.brendalcf.meu_bolso.entity.Transaction.*;
import com.brendalcf.meu_bolso.repository.*;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class BudgetService {

    private static final BigDecimal ZERO = BigDecimal.ZERO;

    private final MonthlyBudgetRepository budgetRepository;
    private final CategoryBudgetRepository limitRepository;
    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;

    public BudgetService(
            MonthlyBudgetRepository budgetRepository,
            CategoryBudgetRepository limitRepository,
            CategoryRepository categoryRepository,
            TransactionRepository transactionRepository) {

        this.budgetRepository = budgetRepository;
        this.limitRepository = limitRepository;
        this.categoryRepository = categoryRepository;
        this.transactionRepository = transactionRepository;
    }

    public DashboardResponse updateBudget(
            Long userId,
            String month,
            BudgetRequest request) {

        MonthlyBudget budget = getOrCreate(userId, parseMonth(month));

        budget.update(
                request.monthlyIncome(),
                request.reservedAmount()
        );

        budgetRepository.saveAndFlush(budget);

        return dashboard(userId, month);
    }

    public DashboardResponse updateLimit(
            Long userId,
            String month,
            Long categoryId,
            CategoryLimitRequest request) {

        if (categoryRepository
                .findByIdAndUserId(categoryId, userId).isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Category not found");
        }

        MonthlyBudget budget = getOrCreate(
                userId, parseMonth(month));

        CategoryBudget limit = limitRepository
                .findByUserIdAndMonthlyBudgetIdAndCategoryId(
                        userId, budget.getId(), categoryId)
                .orElseGet(() -> new CategoryBudget(
                        userId, budget.getId(), categoryId));

        limit.setLimitAmount(request.limitAmount());
        limitRepository.saveAndFlush(limit);

        return dashboard(userId, month);
    }

    @Transactional(readOnly = true)
    public DashboardResponse dashboard(Long userId, String month) {

        YearMonth reference = parseMonth(month);
        LocalDate start = reference.atDay(1);
        LocalDate end = reference.plusMonths(1).atDay(1);

        MonthlyBudget budget = budgetRepository
                .findByUserIdAndReferenceMonth(userId, start)
                .orElse(null);

        BigDecimal monthlyIncome = budget == null
                ? ZERO : budget.getMonthlyIncome();

        BigDecimal reserved = budget == null
                ? ZERO : budget.getReservedAmount();

        List<Transaction> confirmed = transactionRepository
                .findAllByUserIdAndTransactionDateGreaterThanEqualAndTransactionDateLessThanOrderByTransactionDateDescIdDesc(
                        userId, start, end)
                .stream()
                .filter(t -> t.getStatus() == Status.CONFIRMED)
                .toList();

        List<Transaction> expenses = confirmed.stream()
                .filter(t -> t.getType() == Type.EXPENSE)
                .toList();

        BigDecimal extraIncome = confirmed.stream()
                .filter(t -> t.getType() == Type.INCOME)
                .map(Transaction::getAmount)
                .reduce(ZERO, BigDecimal::add);

        BigDecimal totalIncome = monthlyIncome.add(extraIncome);

        BigDecimal totalExpenses = expenses.stream()
                .map(Transaction::getAmount)
                .reduce(ZERO, BigDecimal::add);

        BigDecimal pending = transactionRepository
                .findAllByUserIdAndStatusAndDueDateGreaterThanEqualAndDueDateLessThan(
                        userId, Status.PENDING, start, end)
                .stream()
                .filter(t -> t.getType() == Type.EXPENSE)
                .map(Transaction::getAmount)
                .reduce(ZERO, BigDecimal::add);

        BigDecimal remaining = totalIncome.subtract(totalExpenses);

        BigDecimal free = remaining
                .subtract(reserved)
                .subtract(pending);

        int days = daysRemaining(reference);

        BigDecimal daily = days == 0
                ? ZERO
                : free.max(ZERO).divide(
                    BigDecimal.valueOf(days), 2, RoundingMode.DOWN);

        Map<PaymentMethod, BigDecimal> methods =
                new EnumMap<>(PaymentMethod.class);

        for (PaymentMethod method : PaymentMethod.values()) {
            methods.put(method, ZERO);
        }

        expenses.forEach(t ->
                methods.merge(
                    t.getPaymentMethod(),
                    t.getAmount(),
                    BigDecimal::add));

        Map<Long, BigDecimal> categorySpending = expenses.stream()
                .collect(Collectors.groupingBy(
                        Transaction::getCategoryId,
                        Collectors.reducing(
                            ZERO,
                            Transaction::getAmount,
                            BigDecimal::add)));

        Map<Long, BigDecimal> limits = budget == null
                ? Map.of()
                : limitRepository
                    .findAllByUserIdAndMonthlyBudgetId(
                            userId, budget.getId())
                    .stream()
                    .collect(Collectors.toMap(
                            CategoryBudget::getCategoryId,
                            CategoryBudget::getLimitAmount));

        List<CategorySummary> categories = categoryRepository
                .findAllByUserIdOrderByIdAsc(userId)
                .stream()
                .map(category -> {

                    BigDecimal spent = categorySpending
                            .getOrDefault(category.getId(), ZERO);

                    BigDecimal limit = limits.get(category.getId());

                    return new CategorySummary(
                            category.getId(),
                            category.getName(),
                            category.getColor(),
                            spent,
                            limit,
                            limit == null ? null : limit.subtract(spent),
                            percentage(spent, limit));
                })
                .toList();

        return new DashboardResponse(
                month,
                monthlyIncome,
                extraIncome,
                totalIncome,
                totalExpenses,
                remaining,
                reserved,
                pending,
                free,
                daily,
                percentage(totalExpenses, totalIncome),
                days,
                methods,
                categories);
    }

    private MonthlyBudget getOrCreate(
            Long userId,
            YearMonth reference) {

        LocalDate date = reference.atDay(1);

        return budgetRepository
                .findByUserIdAndReferenceMonth(userId, date)
                .orElseGet(() -> budgetRepository.saveAndFlush(
                        new MonthlyBudget(userId, date)));
    }

    private BigDecimal percentage(
            BigDecimal value,
            BigDecimal total) {

        if (total == null || total.signum() == 0) {
            return null;
        }

        return value.multiply(BigDecimal.valueOf(100))
                .divide(total, 2, RoundingMode.HALF_UP);
    }

    private int daysRemaining(YearMonth reference) {
        LocalDate today = LocalDate.now(
                ZoneId.of("America/Sao_Paulo"));

        YearMonth current = YearMonth.from(today);

        if (reference.isBefore(current)) {
            return 0;
        }

        if (reference.isAfter(current)) {
            return reference.lengthOfMonth();
        }

        return reference.lengthOfMonth()
                - today.getDayOfMonth() + 1;
    }

    private YearMonth parseMonth(String month) {
        try {
            return YearMonth.parse(month);
        } catch (DateTimeParseException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid month. Use YYYY-MM");
        }
    }
}
