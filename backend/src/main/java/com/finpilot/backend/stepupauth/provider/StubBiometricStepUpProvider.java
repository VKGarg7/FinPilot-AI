package com.finpilot.backend.stepupauth.provider;

import com.finpilot.backend.stepupauth.domain.StepUpMethod;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Placeholder for on-device biometric re-confirmation. Real biometric attestation
 * happens client-side (Face ID / fingerprint) and is asserted to the backend as an
 * opaque signed token; verification here stands in for that signature check until the
 * client-side biometric integration and AUTH-015 platform auth exist. The challenge
 * secret is a per-challenge nonce the client must echo back signed, so a captured
 * previous biometric result can't be replayed.
 */
@Component
public class StubBiometricStepUpProvider implements StepUpVerificationProvider {

    @Override
    public StepUpMethod method() {
        return StepUpMethod.BIOMETRIC;
    }

    @Override
    public StepUpChallengeSecret issueChallenge(UUID userId) {
        String nonce = UUID.randomUUID().toString();
        return new StepUpChallengeSecret(nonce, nonce);
    }

    @Override
    public boolean verify(String userResponse, String challengeSecretHash) {
        return userResponse != null && userResponse.equals(challengeSecretHash);
    }
}
