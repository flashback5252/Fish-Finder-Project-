package com.example.fishfinderapplication.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Centralized exception handling for every REST controller.
 * <p>
 * Every error is returned as JSON: {@code {"timestamp", "status", "error", "message"}}.
 * Internal details (stack traces, upstream URLs, API responses) are logged on the server
 * and never sent to the browser.
 *
 * <table>
 *   <caption>Status mapping</caption>
 *   <tr><th>Cause</th><th>Status</th></tr>
 *   <tr><td>Invalid/missing parameter or body, our own validation</td><td>400</td></tr>
 *   <tr><td>Unknown URL</td><td>404</td></tr>
 *   <tr><td>Wrong HTTP method</td><td>405</td></tr>
 *   <tr><td>Wrong Content-Type</td><td>415</td></tr>
 *   <tr><td>External API returned an error or unusable data</td><td>502</td></tr>
 *   <tr><td>Feature not configured (e.g. no Gemini key)</td><td>503</td></tr>
 *   <tr><td>External API timed out or unreachable</td><td>504</td></tr>
 *   <tr><td>Anything else</td><td>500</td></tr>
 * </table>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // ---------- 400 Bad Request ----------

    /**
     * Our own validation failures (e.g. empty chat question).
     *
     * @param ex the exception
     * @return 400 error response
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {
        return error(HttpStatus.BAD_REQUEST, "Invalid Request Parameter", ex.getMessage());
    }

    /**
     * A required query parameter is missing (e.g. {@code /api/weather} without {@code lat}).
     *
     * @param ex the exception
     * @return 400 error response
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Map<String, Object>> handleMissingParameter(MissingServletRequestParameterException ex) {
        return error(HttpStatus.BAD_REQUEST, "Missing Request Parameter",
                "Required parameter '" + ex.getParameterName() + "' is missing.");
    }

    /**
     * A query parameter can't be converted to the expected type (e.g. {@code lat=abc}).
     *
     * @param ex the exception
     * @return 400 error response
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return error(HttpStatus.BAD_REQUEST, "Invalid Request Parameter",
                "Parameter '" + ex.getName() + "' has an invalid value: " + ex.getValue());
    }

    /**
     * The JSON request body is missing or malformed.
     *
     * @param ex the exception
     * @return 400 error response
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleUnreadableBody(HttpMessageNotReadableException ex) {
        return error(HttpStatus.BAD_REQUEST, "Invalid Request Body", "Request body is missing or is not valid JSON.");
    }

    // ---------- 404 / 405 / 415 ----------

    /**
     * No endpoint matches the URL.
     *
     * @param ex the exception
     * @return 404 error response
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(NoResourceFoundException ex) {
        return error(HttpStatus.NOT_FOUND, "Not Found", "No endpoint at /" + ex.getResourcePath() + ".");
    }

    /**
     * The endpoint exists but doesn't accept this HTTP method.
     *
     * @param ex the exception
     * @return 405 error response
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Map<String, Object>> handleMethodNotAllowed(HttpRequestMethodNotSupportedException ex) {
        return error(HttpStatus.METHOD_NOT_ALLOWED, "Method Not Allowed",
                "Method '" + ex.getMethod() + "' is not supported for this endpoint.");
    }

    /**
     * The request body's Content-Type isn't supported (e.g. text/plain sent to /api/chat).
     *
     * @param ex the exception
     * @return 415 error response
     */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<Map<String, Object>> handleUnsupportedMediaType(HttpMediaTypeNotSupportedException ex) {
        return error(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Unsupported Media Type",
                "Content-Type '" + ex.getContentType() + "' is not supported; use application/json.");
    }

    // ---------- External APIs (USGS, NWS, PFBC, Gemini) ----------

    /**
     * An external API answered with an error status (4xx/5xx).
     *
     * @param ex the exception
     * @return 502 error response
     */
    @ExceptionHandler(RestClientResponseException.class)
    public ResponseEntity<Map<String, Object>> handleUpstreamErrorStatus(RestClientResponseException ex) {
        log.warn("External API returned {}: {}", ex.getStatusCode(), ex.getResponseBodyAsString());
        return error(HttpStatus.BAD_GATEWAY, "External Data Source Error",
                "A live data service (USGS, NWS, PFBC or Gemini) returned an error. Please try again shortly.");
    }

    /**
     * An external API timed out or couldn't be reached (DNS, connection refused, read timeout).
     *
     * @param ex the exception
     * @return 504 error response
     */
    @ExceptionHandler(ResourceAccessException.class)
    public ResponseEntity<Map<String, Object>> handleUpstreamTimeout(ResourceAccessException ex) {
        log.warn("External API unreachable or timed out: {}", ex.getMessage());
        return error(HttpStatus.GATEWAY_TIMEOUT, "External Data Source Timeout",
                "A live data service (USGS, NWS, PFBC or Gemini) did not respond in time. Please try again shortly.");
    }

    /**
     * Any other RestClient failure (e.g. the response couldn't be parsed).
     *
     * @param ex the exception
     * @return 502 error response
     */
    @ExceptionHandler(RestClientException.class)
    public ResponseEntity<Map<String, Object>> handleUpstreamApiError(RestClientException ex) {
        log.warn("External API call failed: {}", ex.getMessage());
        return error(HttpStatus.BAD_GATEWAY, "External Data Source Unavailable",
                "A live data service (USGS, NWS, PFBC or Gemini) sent an unexpected response. Please try again shortly.");
    }

    /**
     * An external API responded, but with data the app can't use.
     *
     * @param ex the exception
     * @return 502 error response
     */
    @ExceptionHandler(ExternalServiceException.class)
    public ResponseEntity<Map<String, Object>> handleExternalService(ExternalServiceException ex) {
        log.warn("Unusable external API response: {}", ex.getMessage());
        return error(HttpStatus.BAD_GATEWAY, "External Data Source Error", ex.getMessage());
    }

    /**
     * A feature isn't configured on this server (e.g. GEMINI_API_KEY not set).
     *
     * @param ex the exception
     * @return 503 error response
     */
    @ExceptionHandler(ServiceUnavailableException.class)
    public ResponseEntity<Map<String, Object>> handleServiceUnavailable(ServiceUnavailableException ex) {
        return error(HttpStatus.SERVICE_UNAVAILABLE, "Service Unavailable", ex.getMessage());
    }

    // ---------- Fallback ----------

    /**
     * Everything else. Other Spring MVC exceptions keep their own 4xx status;
     * anything unexpected is logged with its stack trace and returned as a generic 500.
     *
     * @param ex the exception
     * @return error response with the matching status
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneralError(Exception ex) {
        if (ex instanceof ErrorResponse errorResponse) {
            String detail = errorResponse.getBody().getDetail();
            return error(errorResponse.getStatusCode(), errorResponse.getBody().getTitle(),
                    detail != null ? detail : ex.getMessage());
        }
        log.error("Unexpected server error", ex);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", "Unexpected server error occurred.");
    }

    /** Builds the standard JSON error body. */
    private static ResponseEntity<Map<String, Object>> error(HttpStatusCode status, String error, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", Instant.now().toString());
        body.put("status", status.value());
        body.put("error", error != null ? error : "Error");
        body.put("message", message != null ? message : "");
        return ResponseEntity.status(status).body(body);
    }
}
