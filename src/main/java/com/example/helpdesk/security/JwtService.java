package com.example.helpdesk.security;

import com.example.helpdesk.user.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

/**
 * Tworzy i weryfikuje tokeny JWT.
 *
 * Token = header.payload.signature (każda część w Base64URL).
 *  - payload (claims): sub = username, role = rola, iat = kiedy wydany, exp = kiedy wygasa
 *  - signature: HMAC-SHA(header.payload, secret). jjwt sam dobiera HS256/HS384/HS512
 *    do długości sekretu (np. 49 znaków -> HS384). Bez znajomości sekretu nie da się
 *    zmienić payloadu (np. podmienić roli na ADMIN) tak, żeby podpis się zgadzał.
 */
@Service
public class JwtService {

    public static final String ROLE_CLAIM = "role";

    private final SecretKey key;
    private final JwtProperties properties;

    public JwtService(JwtProperties properties) {
        this.properties = properties;
        // hmacShaKeyFor rzuci WeakKeyException, jeśli sekret ma mniej niż 256 bitów.
        this.key = Keys.hmacShaKeyFor(properties.secret().getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(User user) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(user.getUsername())
                .claim(ROLE_CLAIM, user.getRole().name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(properties.expiration())))
                .signWith(key)
                .compact();
    }

    /**
     * Sprawdza podpis i datę ważności, zwraca claims.
     *
     * @throws JwtException gdy token jest podrobiony, uszkodzony albo wygasł
     *                      (np. ExpiredJwtException, SignatureException, MalformedJwtException)
     */
    public Claims parseAndValidate(String token) throws JwtException {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public long getExpirationSeconds() {
        return properties.expiration().toSeconds();
    }
}
