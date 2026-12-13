package com.example.helpdesk.auth.dto;

/**
 * @param token     JWT do wysyłania w nagłówku "Authorization: Bearer <token>"
 * @param tokenType zawsze "Bearer"
 * @param expiresIn czas życia tokenu w sekundach
 */
public record AuthResponse(String token, String tokenType, long expiresIn) {
}
