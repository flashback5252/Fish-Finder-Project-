package com.example.fishfinderapplication.exception;

/**
 * Thrown when an external API responds successfully but with data the app can't use
 * (e.g. Gemini returns no answer). Mapped to 502 Bad Gateway by {@link GlobalExceptionHandler}.
 */
public class ExternalServiceException extends RuntimeException {

    /**
     * Creates the exception.
     *
     * @param message a description of the problem
     */
    public ExternalServiceException(String message) {
        super(message);
    }
}
