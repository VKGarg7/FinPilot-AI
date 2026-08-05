package com.finpilot.backend.stepupauth.exception;

import com.finpilot.backend.common.exception.SimpleApiException;
import org.springframework.http.HttpStatus;

public class StepUpChallengeNotFoundException extends SimpleApiException {

    public StepUpChallengeNotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, "STEP_UP_CHALLENGE_NOT_FOUND", message);
    }
}
