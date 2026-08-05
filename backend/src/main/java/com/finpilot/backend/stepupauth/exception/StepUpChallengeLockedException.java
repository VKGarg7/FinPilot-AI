package com.finpilot.backend.stepupauth.exception;

import com.finpilot.backend.common.exception.SimpleApiException;
import org.springframework.http.HttpStatus;

/**
 * Thrown once a challenge's attempt budget is exhausted (three wrong OTP codes, per the
 * ticket's failure scenario) — the user is blocked from that action for a cooldown
 * period and must request a fresh challenge, not retry this one.
 */
public class StepUpChallengeLockedException extends SimpleApiException {

    public StepUpChallengeLockedException(String message) {
        super(HttpStatus.TOO_MANY_REQUESTS, "STEP_UP_CHALLENGE_LOCKED", message);
    }
}
