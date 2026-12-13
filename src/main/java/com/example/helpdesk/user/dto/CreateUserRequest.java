package com.example.helpdesk.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(@NotBlank(message = "Nazwa użytkownika nie może być pusta") @Size(min = 3, max = 30, message = "Nazwa użytkownika musi mieć od 3 do 30 znaków") String username,
                                @NotBlank @Email(message = "Niepoprawny format adresu email") String email,
                                @NotBlank(message = "Hasło nie może być puste") @Size(min = 8, max = 72, message = "Hasło musi mieć od 8 do 72 znaków") String password) {
}


