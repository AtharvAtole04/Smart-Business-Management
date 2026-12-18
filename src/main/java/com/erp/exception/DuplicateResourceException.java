package com.erp.exception;

public class DuplicateResourceException extends IllegalArgumentException {

    private static final long serialVersionUID = 1L;

    public DuplicateResourceException(String message) {
        super(message);
    }
}
