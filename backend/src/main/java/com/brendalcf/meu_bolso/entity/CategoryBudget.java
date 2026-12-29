package com.brendalcf.meu_bolso.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "category_budgets")
public class CategoryBudget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "monthly_budget_id", nullable = false)
    private Long monthlyBudgetId;

    @Column(name = "category_id", nullable = false)
    private Long categoryId;

    @Column(name = "limit_amount", precision = 14, scale = 2)
    private BigDecimal limitAmount;

    protected CategoryBudget() {
    }

    public CategoryBudget(
            Long userId,
            Long monthlyBudgetId,
            Long categoryId) {

        this.userId = userId;
        this.monthlyBudgetId = monthlyBudgetId;
        this.categoryId = categoryId;
    }

    public void setLimitAmount(BigDecimal limitAmount) {
        this.limitAmount = limitAmount;
    }

    public Long getCategoryId() { return categoryId; }

    public BigDecimal getLimitAmount() { return limitAmount; }
}
