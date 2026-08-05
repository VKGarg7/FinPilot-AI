package com.finpilot.backend.stepupauth.provider;

import com.finpilot.backend.stepupauth.domain.StepUpMethod;

import java.util.UUID;

/**
 * Boundary to the real authentication mechanisms (biometric hardware attestation, OTP
 * delivery via SMS/email, password verification) that a step-up challenge is checked
 * against. Kept behind an interface — like {@code AccountAggregatorClient} for the
 * account-linking module — so the step-up domain/service logic doesn't couple to
 * infrastructure that doesn't exist yet (AUTH-015 platform auth, an SMS/email gateway).
 * Every implementation must perform a *fresh* check; none may be satisfied by data
 * cached from the user's original app login.
 */
public interface StepUpVerificationProvider {

    StepUpMethod method();

    /** Issues a new challenge secret for this method (e.g. generates and "sends" an OTP). */
    StepUpChallengeSecret issueChallenge(UUID userId);

    /** Verifies a user-supplied response (OTP code, password, biometric assertion) against the stored hash. */
    boolean verify(String userResponse, String challengeSecretHash);
}
