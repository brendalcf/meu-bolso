package com.brendalcf.meu_bolso.controller;

import com.brendalcf.meu_bolso.dto.BudgetDtos.*;
import com.brendalcf.meu_bolso.service.BudgetService;

import jakarta.validation.Valid;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/budgets")
public class BudgetController {

    private final BudgetService service;

    public BudgetController(BudgetService service) {
        this.service = service;
    }

    @GetMapping("/{month}")
    public DashboardResponse dashboard(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String month) {

        return service.dashboard(userId(jwt), month);
    }

    @PutMapping("/{month}")
    public DashboardResponse updateBudget(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String month,
            @Valid @RequestBody BudgetRequest request) {

        return service.updateBudget(userId(jwt), month, request);
    }

    @PutMapping("/{month}/categories/{categoryId}")
    public DashboardResponse updateLimit(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String month,
            @PathVariable Long categoryId,
            @Valid @RequestBody CategoryLimitRequest request) {

        return service.updateLimit(
                userId(jwt), month, categoryId, request);
    }

    private Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}
