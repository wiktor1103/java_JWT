package com.example.helpdesk.user;

public class UsernameAlreadyExistsException extends RuntimeException {
    public UsernameAlreadyExistsException(String username) {
        super("Użytkownik o nazwie '" + username + "' już istnieje");
    }
}
