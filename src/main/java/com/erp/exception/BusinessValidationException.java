package com.erp.exception;

public class BusinessValidationException extends IllegalArgumentException {

    private static final long serialVersionUID = 1L;

    public BusinessValidationException(String message) {
        super(message);
    }
}
