package com.example.fishfinderapplication.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientException;

import java.time.Instant;
import java.util.Map;

/**
 * Centralized exception handling for the application.
 * Ensures external API outages and other errors return clean JSON error responses.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles RestClientException when external APIs (USGS, NWS, PFBC) are unavailable.
     *
     * @param ex the RestClientException that occurred
     * @return a map containing error details with BAD_GATEWAY status
     */
    @ExceptionHandler(RestClientException.class)
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    public Object handleUpstreamApiError(RestClientException ex) {
        return Map.of(
                "timestamp", Instant.now().toString(),
                "error", "External Data Source Unavailable",
                "message", "Live USGS, NWS, or PFBC service did not respond: " + ex.getMessage()
        );
    }

    /**
     * Handles IllegalArgumentException for invalid request parameters.
     *
     * @param ex the IllegalArgumentException that occurred
     * @return a map containing error details with BAD_REQUEST status
     */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Object handleBadRequest(IllegalArgumentException ex) {
        return Map.of(
                "timestamp", Instant.now().toString(),
                "error", "Invalid Request Parameter",
                "message", ex.getMessage()
        );
    }

    /**
     * Handles general exceptions that are not caught by more specific handlers.
     *
     * @param ex the Exception that occurred
     * @return a map containing error details with INTERNAL_SERVER_ERROR status
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Object handleGeneralError(Exception ex) {
        return Map.of(
                "timestamp", Instant.now().toString(),
                "error", "Internal Server Error",
                "message", "Unexpected server error occurred."
        );
    }
}