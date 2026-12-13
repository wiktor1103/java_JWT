package com.example.helpdesk.security;

import com.example.helpdesk.user.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Filtr uruchamiany raz na każde żądanie, PRZED standardowym filtrem logowania Springa.
 *
 * 1. Brak nagłówka "Authorization: Bearer ..." -> nic nie robimy, żądanie idzie dalej
 *    jako anonimowe. Jeśli endpoint wymaga logowania, Spring zwróci 401 (RestAuthenticationEntryPoint).
 * 2. Jest token -> sprawdzamy podpis i ważność (JwtService), potem czy użytkownik nadal istnieje w bazie.
 * 3. Wszystko OK -> wkładamy Authentication do SecurityContext. Od tej chwili Spring "wie",
 *    kto wysłał żądanie i jaką ma rolę (ROLE_USER / ROLE_ADMIN).
 *
 * Nie ma sesji: przy następnym żądaniu wszystko dzieje się od nowa na podstawie tokenu.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    /** Atrybut żądania, w którym zostawiamy powód odrzucenia tokenu dla EntryPointa. */
    public static final String JWT_ERROR_ATTRIBUTE = "jwt_error";

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(JwtService jwtService, UserRepository userRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith(BEARER_PREFIX)) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = header.substring(BEARER_PREFIX.length()).trim();
        try {
            Claims claims = jwtService.parseAndValidate(token);
            String username = claims.getSubject();
            String role = claims.get(JwtService.ROLE_CLAIM, String.class);

            // Token może być poprawny, ale użytkownika w międzyczasie usunięto.
            if (username != null && role != null && userRepository.existsByUsername(username)) {
                var authority = new SimpleGrantedAuthority("ROLE_" + role);
                var authentication = new UsernamePasswordAuthenticationToken(username, null, List.of(authority));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } else {
                request.setAttribute(JWT_ERROR_ATTRIBUTE, "Użytkownik z tokenu nie istnieje");
            }
        } catch (ExpiredJwtException e) {
            request.setAttribute(JWT_ERROR_ATTRIBUTE, "Token wygasł");
        } catch (JwtException | IllegalArgumentException e) {
            request.setAttribute(JWT_ERROR_ATTRIBUTE, "Nieprawidłowy token");
        }

        filterChain.doFilter(request, response);
    }
}
