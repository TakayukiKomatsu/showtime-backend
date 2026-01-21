package org.example.showtimebackend.common.exception;

/**
 * Exception thrown when a bad request is made (invalid input, validation failure, etc.)
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }

    public BadRequestException(String message, Throwable cause) {
        super(message, cause);
    }
}
