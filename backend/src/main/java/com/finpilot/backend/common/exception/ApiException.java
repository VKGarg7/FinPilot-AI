package com.finpilot.backend.common.exception;

import org.springframework.http.HttpStatus;

import java.util.Map;

/**
 * Base for exceptions that should be reported to API clients as a structured
 * {error, message, ...extra} JSON body via {@link GlobalApiExceptionHandler}, instead
 * of each feature module hand-rolling its own @RestControllerAdvice for the same shape.
 */
public abstract class ApiException extends RuntimeException {

    protected ApiException(String message) {
        super(message);
    }

    public abstract HttpStatus status();

    public abstract String errorCode();

    /** Extra fields merged into the error body, e.g. {"existingLinkedAccountId": ...}. Empty by default. */
    public Map<String, Object> extraFields() {
        return Map.of();
    }
}
