package com.brendalcf.meu_bolso.repository;

import com.brendalcf.meu_bolso.entity.MonthlyBudget;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface MonthlyBudgetRepository
        extends JpaRepository<MonthlyBudget, Long> {

    Optional<MonthlyBudget> findByUserIdAndReferenceMonth(
            Long userId,
            LocalDate referenceMonth);
}
