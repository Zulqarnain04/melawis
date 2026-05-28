package com.systemdesign.melawis.common.exception;

/**
 * Used when the request data is invalid or cannot be processed.
 * Example: invalid maintenance status, invalid role, or missing business rule.
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}