package com.opd.exception;

/**
 * Thrown when a requested entity (patient, appointment, consultation) does not exist.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
