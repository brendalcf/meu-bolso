package com.brendalcf.meu_bolso.service;

import com.brendalcf.meu_bolso.dto.GoalDtos.*;
import com.brendalcf.meu_bolso.entity.FinancialGoal;
import com.brendalcf.meu_bolso.repository.FinancialGoalRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@Transactional
public class FinancialGoalService {

    private final FinancialGoalRepository repository;

    public FinancialGoalService(FinancialGoalRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<GoalResponse> findAll(Long userId) {
        return repository.findAllByUserIdOrderByIdAsc(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public GoalResponse create(Long userId, GoalRequest request) {
        return save(new FinancialGoal(userId), request);
    }

    public GoalResponse update(
            Long userId,
            Long id,
            GoalRequest request) {

        return save(findGoal(userId, id), request);
    }

    public void delete(Long userId, Long id) {
        repository.delete(findGoal(userId, id));
    }

    private FinancialGoal findGoal(Long userId, Long id) {
        return repository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Financial goal not found"));
    }

    private GoalResponse save(
            FinancialGoal goal,
            GoalRequest request) {

        goal.update(
            request.name().strip(),
            request.targetAmount(),
            request.savedAmount(),
            request.targetDate()
        );

        return toResponse(repository.saveAndFlush(goal));
    }

    private GoalResponse toResponse(FinancialGoal goal) {
        BigDecimal remaining = goal.getTargetAmount()
                .subtract(goal.getSavedAmount())
                .max(BigDecimal.ZERO);

        BigDecimal percentage = goal.getSavedAmount()
                .multiply(BigDecimal.valueOf(100))
                .divide(
                    goal.getTargetAmount(),
                    2,
                    RoundingMode.HALF_UP
                );

        boolean completed = goal.getSavedAmount()
                .compareTo(goal.getTargetAmount()) >= 0;

        return new GoalResponse(
            goal.getId(),
            goal.getName(),
            goal.getTargetAmount(),
            goal.getSavedAmount(),
            remaining,
            percentage,
            goal.getTargetDate(),
            completed
        );
    }
}
