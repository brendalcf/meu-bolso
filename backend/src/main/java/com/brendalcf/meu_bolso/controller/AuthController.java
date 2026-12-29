package com.brendalcf.meu_bolso.controller;

import com.brendalcf.meu_bolso.dto.RegisterRequest;
import com.brendalcf.meu_bolso.dto.UserResponse;
import com.brendalcf.meu_bolso.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.brendalcf.meu_bolso.dto.LoginRequest;
import com.brendalcf.meu_bolso.dto.LoginResponse;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(
            @Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }
    @PostMapping("/login")
public LoginResponse login(
        @Valid @RequestBody LoginRequest request) {
    return authService.login(request);
}

@GetMapping("/me")
public UserResponse me(@AuthenticationPrincipal Jwt jwt) {
    return authService.getCurrentUser(
            Long.valueOf(jwt.getSubject())
    );
}
}
