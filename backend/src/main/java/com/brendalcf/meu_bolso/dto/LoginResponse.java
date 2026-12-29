package com.brendalcf.meu_bolso.dto;

public record LoginResponse(
    String accessToken,
    String tokenType,
    long expiresIn
) {
}
