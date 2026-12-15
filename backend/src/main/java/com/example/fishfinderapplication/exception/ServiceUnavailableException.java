package com.example.fishfinderapplication.exception;

/**
 * Thrown when a feature can't run because it isn't configured (e.g. no Gemini API key).
 * Mapped to 503 Service Unavailable by {@link GlobalExceptionHandler}.
 */
public class ServiceUnavailableException extends RuntimeException {

    /**
     * Creates the exception.
     *
     * @param message a description of what is not configured
     */
    public ServiceUnavailableException(String message) {
        super(message);
    }
}
