package com.example.helpdesk.user;

/**
 * Rola uzytkownika. Trafia do bazy (jako tekst) i do tokenu JWT (claim "role"),
 * dzieki czemu mozna pozniej robic RBAC, np. hasRole("ADMIN").
 */
public enum Role {
    USER,
    ADMIN
}
