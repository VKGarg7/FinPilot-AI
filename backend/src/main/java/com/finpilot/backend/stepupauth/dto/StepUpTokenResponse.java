package com.finpilot.backend.stepupauth.dto;

import java.time.Instant;
import java.util.UUID;

/**
 * The redeemable grant returned after successful verification. Callers pass
 * {@code challengeId} back as the {@code X-Step-Up-Token} header on the gated request;
 * it is valid only for the action it was issued for, until {@code graceExpiresAt}.
 */
public record StepUpTokenResponse(UUID challengeId, Instant graceExpiresAt) {
}
