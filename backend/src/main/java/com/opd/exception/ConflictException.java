package com.opd.exception;

/**
 * Thrown when an operation violates business state rules (e.g., completing an already completed consultation).
 */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
