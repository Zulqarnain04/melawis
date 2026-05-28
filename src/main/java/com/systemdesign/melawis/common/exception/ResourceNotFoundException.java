package com.systemdesign.melawis.common.exception;

/**
 * Used when a requested database record cannot be found.
 * Example: user not found, announcement not found, maintenance request not found.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}