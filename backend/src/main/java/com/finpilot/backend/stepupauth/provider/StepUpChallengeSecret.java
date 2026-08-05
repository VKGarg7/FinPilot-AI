package com.finpilot.backend.stepupauth.provider;

/**
 * A freshly issued challenge secret: {@code plaintext} is delivered to the user (e.g.
 * the OTP code sent by SMS/email, or a biometric prompt nonce), while only
 * {@code hash} is persisted on {@link com.finpilot.backend.stepupauth.domain.StepUpChallenge}.
 * Never log or persist the plaintext value.
 */
public record StepUpChallengeSecret(String plaintext, String hash) {
}
