package com.example.helpdesk;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;


@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler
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


}
