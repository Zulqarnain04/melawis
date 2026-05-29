package com.systemdesign.melawis.common.exception;

/**
 * Thrown when a client exceeds the allowed request rate.
 * Carries retryAfterSeconds so the handler can set the Retry-After header.
 */
public class TooManyRequestsException extends RuntimeException {

    private final long retryAfterSeconds;

    public TooManyRequestsException(String message, long retryAfterSeconds) {
        super(message);
        this.retryAfterSeconds = retryAfterSeconds;
    }

    public long getRetryAfterSeconds() {
        return retryAfterSeconds;
    }
}