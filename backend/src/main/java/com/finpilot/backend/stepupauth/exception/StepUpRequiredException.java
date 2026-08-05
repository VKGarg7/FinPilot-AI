package com.finpilot.backend.stepupauth.exception;

import com.finpilot.backend.common.exception.ApiException;
import com.finpilot.backend.stepupauth.domain.SensitiveAction;
import org.springframework.http.HttpStatus;

import java.util.Map;

/**
 * Thrown by the step-up enforcement layer when a request targets a
 * {@link SensitiveAction} without presenting a valid, redeemed step-up token. The
 * gated action must never partially execute before this is raised.
 */
public class StepUpRequiredException extends ApiException {

    private final SensitiveAction action;

    public StepUpRequiredException(SensitiveAction action) {
        super("Step-up verification is required before this action can proceed: " + action);
        this.action = action;
    }

    @Override
    public HttpStatus status() {
        return HttpStatus.FORBIDDEN;
    }

    @Override
    public String errorCode() {
        return "STEP_UP_REQUIRED";
    }

    @Override
    public Map<String, Object> extraFields() {
        return Map.of("action", action.name());
    }
}
