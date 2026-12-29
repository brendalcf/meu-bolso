package com.brendalcf.meu_bolso.controller;

import com.brendalcf.meu_bolso.dto.GoalDtos.*;
import com.brendalcf.meu_bolso.service.FinancialGoalService;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/goals")
public class FinancialGoalController {

    private final FinancialGoalService service;

    public FinancialGoalController(FinancialGoalService service) {
        this.service = service;
    }

    @GetMapping
    public List<GoalResponse> findAll(
            @AuthenticationPrincipal Jwt jwt) {

        return service.findAll(userId(jwt));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GoalResponse create(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody GoalRequest request) {

        return service.create(userId(jwt), request);
    }

    @PutMapping("/{id}")
    public GoalResponse update(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long id,
            @Valid @RequestBody GoalRequest request) {

        return service.update(userId(jwt), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long id) {

        service.delete(userId(jwt), id);
    }

    private Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}
