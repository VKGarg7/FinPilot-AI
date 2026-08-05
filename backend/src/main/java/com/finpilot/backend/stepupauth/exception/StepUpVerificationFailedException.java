package com.finpilot.backend.stepupauth.exception;

import com.finpilot.backend.common.exception.ApiException;
import org.springframework.http.HttpStatus;

import java.util.Map;

public class StepUpVerificationFailedException extends ApiException {

    private final int remainingAttempts;

    public StepUpVerificationFailedException(String message, int remainingAttempts) {
        super(message);
        this.remainingAttempts = remainingAttempts;
    }

    @Override
    public HttpStatus status() {
        return HttpStatus.UNAUTHORIZED;
    }

    @Override
    public String errorCode() {
        return "STEP_UP_VERIFICATION_FAILED";
    }

    @Override
    public Map<String, Object> extraFields() {
        return Map.of("remainingAttempts", remainingAttempts);
    }
}
