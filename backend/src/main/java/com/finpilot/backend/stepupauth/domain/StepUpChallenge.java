package com.finpilot.backend.stepupauth.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * A single fresh-verification attempt gating one sensitive action (AUTH-013). A
 * verified challenge is a one-time-use grant, valid only for the action it was issued
 * for (or a short grace window for a batch of related actions) — never a general
 * session-wide unlock. Verification must never be satisfied by data cached from the
 * original login; each challenge issues its own OTP/biometric nonce.
 */
@Entity
@Table(name = "step_up_challenge")
public class StepUpChallenge {

    private static final int MAX_ATTEMPTS = 3;

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false)
    private SensitiveAction action;

    @Enumerated(EnumType.STRING)
    @Column(name = "method", nullable = false)
    private StepUpMethod method;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private StepUpStatus status;

    @Column(name = "challenge_secret_hash", nullable = false)
    private String challengeSecretHash;

    @Column(name = "attempt_count", nullable = false)
    private int attemptCount;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "verified_at")
    private Instant verifiedAt;

    /** End of the grace window during which this verified challenge may still be redeemed. */
    @Column(name = "grace_expires_at")
    private Instant graceExpiresAt;

    @Column(name = "consumed_at")
    private Instant consumedAt;

    protected StepUpChallenge() {
    }

    public StepUpChallenge(UUID id, UUID userId, SensitiveAction action, StepUpMethod method,
                            String challengeSecretHash, Instant createdAt, Instant expiresAt) {
        this.id = id;
        this.userId = userId;
        this.action = action;
        this.method = method;
        this.status = StepUpStatus.PENDING;
        this.challengeSecretHash = challengeSecretHash;
        this.attemptCount = 0;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public SensitiveAction getAction() {
        return action;
    }

    public StepUpMethod getMethod() {
        return method;
    }

    public StepUpStatus getStatus() {
        return status;
    }

    public String getChallengeSecretHash() {
        return challengeSecretHash;
    }

    public int getAttemptCount() {
        return attemptCount;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public Instant getGraceExpiresAt() {
        return graceExpiresAt;
    }

    public boolean isExpired(Instant now) {
        return now.isAfter(expiresAt);
    }

    public boolean isLockedOut() {
        return attemptCount >= MAX_ATTEMPTS;
    }

    /**
     * Records a failed verification attempt. Once the attempt budget is exhausted the
     * challenge is permanently failed — a fresh challenge must be requested rather than
     * retried, matching login-OTP rate-limiting behavior.
     */
    public void recordFailedAttempt() {
        this.attemptCount++;
        if (isLockedOut()) {
            this.status = StepUpStatus.FAILED;
        }
    }

    public void markVerified(Instant now, Instant graceExpiresAt) {
        this.status = StepUpStatus.VERIFIED;
        this.verifiedAt = now;
        this.graceExpiresAt = graceExpiresAt;
    }

    public void markExpired() {
        this.status = StepUpStatus.EXPIRED;
    }

    /** Redeems the single-use grant for the action it was issued for. */
    public void consume(Instant now) {
        this.status = StepUpStatus.CONSUMED;
        this.consumedAt = now;
    }

    /** A verified, not-yet-consumed challenge still within its grace window, for this exact action. */
    public boolean isRedeemableFor(SensitiveAction requestedAction, Instant now) {
        return status == StepUpStatus.VERIFIED
                && action == requestedAction
                && graceExpiresAt != null
                && now.isBefore(graceExpiresAt);
    }
}
