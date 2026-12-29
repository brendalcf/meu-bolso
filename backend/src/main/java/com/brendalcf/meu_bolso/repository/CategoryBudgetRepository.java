package com.brendalcf.meu_bolso.repository;

import com.brendalcf.meu_bolso.entity.CategoryBudget;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryBudgetRepository
        extends JpaRepository<CategoryBudget, Long> {

    List<CategoryBudget> findAllByUserIdAndMonthlyBudgetId(
            Long userId,
            Long monthlyBudgetId);

    Optional<CategoryBudget>
        findByUserIdAndMonthlyBudgetIdAndCategoryId(
            Long userId,
            Long monthlyBudgetId,
            Long categoryId);
}
