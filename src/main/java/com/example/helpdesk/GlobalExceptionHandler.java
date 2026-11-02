package com.example.helpdesk;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler
    ResponseEntity<ValidationErrorResponse> handleValidation(MethodArgumentNotValidException exception){
        BindingResult bindingResult = exception.getBindingResult();
        FieldError fieldError = bindingResult.getFieldError();
        if (fieldError != null){
            ValidationErrorResponse validationErrorResponse = new ValidationErrorResponse(fieldError.getField(),fieldError.getDefaultMessage());
            return ResponseEntity.badRequest().body(validationErrorResponse);
        }else {
            return ResponseEntity.badRequest().body(new ValidationErrorResponse(null,"Niepoprawne dane użytkownika"));
        }

    }


}
