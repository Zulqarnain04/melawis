package com.systemdesign.melawis.common.exception;

/**
 * Used when the logged-in user is authenticated
 * but does not have permission to perform an action.
 *
 * Example: resident trying to delete an announcement.
 */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }
}