package com.finpilot.backend.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Base for the common case of an {@link ApiException} with a fixed status and error
 * code and no extra response fields - covers most "not found" / "not allowed" style
 * exceptions across modules so they don't each reimplement status()/errorCode().
 * Exceptions that need extraFields() or extra constructor state still extend
 * ApiException directly (e.g. DuplicateAccountLinkException, StepUpRequiredException).
 */
public abstract class SimpleApiException extends ApiException {

    private final HttpStatus status;
    private final String errorCode;

    protected SimpleApiException(HttpStatus status, String errorCode, String message) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }

    @Override
    public final HttpStatus status() {
        return status;
    }

    @Override
    public final String errorCode() {
        return errorCode;
    }
}
