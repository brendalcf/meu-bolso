package com.brendalcf.meu_bolso.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "monthly_budgets")
public class MonthlyBudget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "reference_month", nullable = false)
    private LocalDate referenceMonth;

    @Column(name = "monthly_income", precision = 14, scale = 2)
    private BigDecimal monthlyIncome = BigDecimal.ZERO;

    @Column(name = "reserved_amount", precision = 14, scale = 2)
    private BigDecimal reservedAmount = BigDecimal.ZERO;

    protected MonthlyBudget() {
    }

    public MonthlyBudget(Long userId, LocalDate referenceMonth) {
        this.userId = userId;
        this.referenceMonth = referenceMonth;
    }

    public void update(BigDecimal income, BigDecimal reservedAmount) {
        this.monthlyIncome = income;
        this.reservedAmount = reservedAmount;
    }

    public Long getId() { return id; }

    public BigDecimal getMonthlyIncome() { return monthlyIncome; }

    public BigDecimal getReservedAmount() { return reservedAmount; }
}
