package com.alatoo.lms.exception;

/** Thrown by the service layer when a business rule is violated; shown to the user as a flash message. */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
