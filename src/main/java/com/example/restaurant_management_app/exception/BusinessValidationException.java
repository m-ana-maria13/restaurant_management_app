package com.example.restaurant_management_app.exception;

public class BusinessValidationException extends RuntimeException {
    private final String field; // numele câmpului vinovat

    public BusinessValidationException(String field, String message) {
        super(message);
        this.field = field;
    }

    public BusinessValidationException(String message) {
        this(null, message);
    }

    public String getField() {
        return field;
    }
}