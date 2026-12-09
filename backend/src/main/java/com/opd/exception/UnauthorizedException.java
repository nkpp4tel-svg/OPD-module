package com.opd.exception;

/**
 * Thrown when login credentials or a session token are invalid.
 */
public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}
