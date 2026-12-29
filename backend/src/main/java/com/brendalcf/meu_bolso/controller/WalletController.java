package com.brendalcf.meu_bolso.controller;

import com.brendalcf.meu_bolso.dto.WalletDtos.*;
import com.brendalcf.meu_bolso.service.WalletService;
import jakarta.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class WalletController {

    private final WalletService service;

    public WalletController(WalletService service) {
        this.service = service;
    }

    @GetMapping("/cards")
    public List<CardResponse> cards(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate referenceDate) {

        return service.findAll(userId(jwt), referenceDate);
    }

    @PostMapping("/cards")
    @ResponseStatus(HttpStatus.CREATED)
    public CardResponse create(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CardRequest request) {

        return service.create(userId(jwt), request);
    }

    @PutMapping("/cards/{id}")
    public CardResponse update(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long id,
            @Valid @RequestBody CardRequest request) {

        return service.update(userId(jwt), id, request);
    }

    @DeleteMapping("/cards/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long id) {

        service.delete(userId(jwt), id);
    }

    @GetMapping("/reminders")
    public List<ReminderResponse> reminders(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate referenceDate) {

        return service.reminders(userId(jwt), referenceDate);
    }

    private Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}
