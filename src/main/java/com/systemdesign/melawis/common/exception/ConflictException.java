package com.systemdesign.melawis.common.exception;

/**
 * Used when the request conflicts with existing data.
 * Example: trying to create a user with an email that already exists.
 */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}