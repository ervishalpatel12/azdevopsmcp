package com.mymcp.azdevopsmcp.exception;

/**
 * Exception thrown when validation of input parameters fails.
 */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
