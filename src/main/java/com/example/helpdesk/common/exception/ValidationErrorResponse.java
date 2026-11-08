package com.example.helpdesk.common.exception;

public record ValidationErrorResponse(String field, String message) {
}
