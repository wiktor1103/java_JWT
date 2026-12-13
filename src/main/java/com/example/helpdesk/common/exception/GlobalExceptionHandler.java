package com.example.helpdesk.common.exception;

import com.example.helpdesk.user.UserNotFoundException;
import com.example.helpdesk.user.UsernameAlreadyExistsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.List;


@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<List<ValidationErrorResponse>> handleValidation(MethodArgumentNotValidException exception) {

        BindingResult bindingResult = exception.getBindingResult();
        List<FieldError> fieldErrors = bindingResult.getFieldErrors();

        if (!fieldErrors.isEmpty()) {
            List<ValidationErrorResponse> validationErrorResponses = fieldErrors.stream().map(x -> new ValidationErrorResponse(x.getField(),x.getDefaultMessage())).toList();
            return ResponseEntity.badRequest().body(validationErrorResponses);
        } else {
            return ResponseEntity.badRequest().body(List.of(new ValidationErrorResponse(null, "Niepoprawne dane użytkownika")) );
        }

    }

    @ExceptionHandler(UserNotFoundException.class)
    ResponseEntity<ErrorResponse> handleUserNotFound (UserNotFoundException exception){
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(exception.getMessage()));
    }


    @ExceptionHandler(UsernameAlreadyExistsException.class)
    ResponseEntity<ErrorResponse> handleUsernameTaken(UsernameAlreadyExistsException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(exception.getMessage()));
    }

    // Złe dane logowania w /api/auth/login. Celowo jeden ogólny komunikat:
    // nie zdradzamy, czy istnieje taki użytkownik.
    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<ErrorResponse> handleAuthentication(AuthenticationException exception) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse("Nieprawidłowa nazwa użytkownika lub hasło"));
    }
}
