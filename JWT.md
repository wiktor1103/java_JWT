# Uwierzytelnianie JWT – jak to działa

## Uruchomienie

```bash
# Wszystkie zmienne są opisane w pliku .env.example (skopiuj go jako .env i uzupełnij).
export DB_URL=jdbc:postgresql://localhost:5432/helpdesk   # opcjonalnie, to jest wartość domyślna
export DB_USERNAME=postgres                 # opcjonalnie, domyślnie postgres
export DB_PASSWORD=...
export JWT_SECRET='min-32-znaki-losowego-tekstu-tylko-dla-ciebie'
export JWT_EXPIRATION=1h                    # opcjonalnie, domyślnie 1h (np. 30s do testu wygaśnięcia)
./mvnw spring-boot:run
```

Sekret i czas życia są w `application.properties` jako `${JWT_SECRET}` i `${JWT_EXPIRATION:1h}`,
więc w kodzie nie ma żadnych tajnych wartości. Za krótki sekret (< 32 znaki) = aplikacja nie wstanie (`WeakKeyException`).

## Przepływ krok po kroku

1. **Rejestracja** `POST /api/auth/register` `{username, email, password}` → `201`.
   `UserService` hashuje hasło (`BCryptPasswordEncoder`) i nadaje rolę `USER`. W bazie jest tylko hash `$2a$10$...`.
2. **Logowanie** `POST /api/auth/login` `{username, password}` → `{token, tokenType: "Bearer", expiresIn}`.
   `AuthenticationManager` → `DaoAuthenticationProvider` → `DatabaseUserDetailsService` pobiera użytkownika,
   `passwordEncoder.matches()` porównuje hasło z hashem. Gdy się zgadza, `JwtService` podpisuje token
   z `sub` (username), `role`, `iat`, `exp`.
3. **Każde kolejne żądanie** wysyła `Authorization: Bearer <token>`.
   `JwtAuthenticationFilter` sprawdza **podpis**, **ważność (`exp`)** i czy **użytkownik nadal istnieje**,
   po czym wkłada do `SecurityContext` uwierzytelnienie z uprawnieniem `ROLE_<rola z tokenu>`.
4. **Autoryzacja**: `SecurityConfig` decyduje, kto ma dostęp. Publiczne są tylko `/api/auth/login`
   i `/api/auth/register`, `DELETE /users/**` wymaga `ADMIN` (przykład RBAC), reszta wymaga tokenu.

## Dlaczego tak

| Element | Po co |
|---|---|
| `SessionCreationPolicy.STATELESS` | Serwer nie trzyma sesji; cała wiedza o użytkowniku jest w tokenie. Łatwo skalować. |
| `csrf.disable()` | CSRF dotyczy ciasteczek sesyjnych. Token w nagłówku nie jest wysyłany automatycznie przez przeglądarkę. |
| Podpis HMAC | Payload JWT jest tylko zakodowany (Base64), nie zaszyfrowany – każdy go przeczyta. Podpis gwarantuje, że nikt go nie zmienił (np. `role: ADMIN`). |
| Rola w tokenie | Filtr nie musi pytać bazy o rolę; `hasRole("ADMIN")` działa od razu. Wada: zmiana roli działa dopiero po nowym logowaniu. |
| `RestAuthenticationEntryPoint` (401) / `RestAccessDeniedHandler` (403) | Błędy z filtrów powstają przed kontrolerem, więc `@RestControllerAdvice` ich nie widzi. Te klasy zwracają ten sam `ErrorResponse {"message": ...}`. |
| 401 vs 403 | 401 = nie wiemy, kim jesteś (brak/zły/wygasły token). 403 = wiemy, ale nie masz uprawnień. |
| Ogólny komunikat przy złym loginie | Nie zdradzamy, czy dany użytkownik istnieje. |

## Odpowiedzi błędów

| Sytuacja | Kod | `message` |
|---|---|---|
| brak tokenu | 401 | Wymagane uwierzytelnienie |
| podrobiony / uszkodzony token | 401 | Nieprawidłowy token |
| wygasły token | 401 | Token wygasł |
| użytkownik z tokenu usunięty | 401 | Użytkownik z tokenu nie istnieje |
| złe hasło przy logowaniu | 401 | Nieprawidłowa nazwa użytkownika lub hasło |
| USER robi `DELETE /users/{id}` | 403 | Brak uprawnień do tego zasobu |
| nazwa zajęta przy rejestracji | 409 | Użytkownik o nazwie '...' już istnieje |

## Postman

Zaimportuj `postman/helpdesk-jwt.postman_collection.json` i uruchom **Run collection**.
Krok 3 zapisuje token do zmiennej `{{token}}`, kolejne kroki go używają. Krok 6 sam podrabia token
(zmienia rolę na ADMIN bez zmiany podpisu). Krok 8 wymaga uruchomienia z `JWT_EXPIRATION=30s` i odczekania.

Jak zrobić admina: `UPDATE users SET role = 'ADMIN' WHERE username = '...';` i zalogować się ponownie.

## Uwaga o istniejących danych

`ddl-auto=update` doda kolumny `password` i `role`, ale starzy użytkownicy będą mieli tam `NULL`
i nie zalogują się. Najprościej utworzyć ich na nowo przez `/api/auth/register`.
