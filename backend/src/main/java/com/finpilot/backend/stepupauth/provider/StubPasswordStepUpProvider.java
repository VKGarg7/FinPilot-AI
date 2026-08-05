package com.finpilot.backend.stepupauth.provider;

import com.finpilot.backend.stepupauth.domain.StepUpMethod;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Placeholder password re-entry check, standing in until AUTH-015 platform auth
 * provides real password/credential verification. Used as the final fallback per the
 * ticket's error-case rules (biometric unavailable -> OTP -> password).
 */
@Component
public class StubPasswordStepUpProvider implements StepUpVerificationProvider {

    @Override
    public StepUpMethod method() {
        return StepUpMethod.PASSWORD;
    }

    @Override
    public StepUpChallengeSecret issueChallenge(UUID userId) {
        return new StepUpChallengeSecret("", "");
    }

    @Override
    public boolean verify(String userResponse, String challengeSecretHash) {
        return userResponse != null && !userResponse.isBlank();
    }
}
