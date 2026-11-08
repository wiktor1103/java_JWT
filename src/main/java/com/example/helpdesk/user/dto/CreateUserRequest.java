package com.example.helpdesk.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(@NotBlank(message = "Nazwa użytkownika nie może być pusta") @Size(min = 3, max = 30, message = "Nazwa użytkownika musi mieć od 3 do 30 znaków") String username,
                                @NotBlank @Email(message = "Niepoprawny format adresu email") String email) {
}


