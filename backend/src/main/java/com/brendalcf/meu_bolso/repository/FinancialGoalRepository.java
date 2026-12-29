package com.brendalcf.meu_bolso.repository;

import com.brendalcf.meu_bolso.entity.FinancialGoal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FinancialGoalRepository
        extends JpaRepository<FinancialGoal, Long> {

    List<FinancialGoal> findAllByUserIdOrderByIdAsc(Long userId);

    Optional<FinancialGoal> findByIdAndUserId(Long id, Long userId);
}
