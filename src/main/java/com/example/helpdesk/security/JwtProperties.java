package com.example.helpdesk.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * Wartości z application.properties (prefiks app.jwt).
 * Dzięki temu sekret i czas życia tokenu nie są zaszyte w kodzie.
 *
 * @param secret     klucz HMAC, min. 32 znaki (256 bitów)
 * @param expiration czas życia tokenu, np. 1h, 15m, 3600s
 */
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(String secret, Duration expiration) {
}
