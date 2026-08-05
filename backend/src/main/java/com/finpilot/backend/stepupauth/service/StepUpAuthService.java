package com.finpilot.backend.stepupauth.service;

import com.finpilot.backend.stepupauth.domain.SensitiveAction;
import com.finpilot.backend.stepupauth.domain.StepUpChallenge;
import com.finpilot.backend.stepupauth.domain.StepUpMethod;
import com.finpilot.backend.stepupauth.exception.StepUpChallengeLockedException;
import com.finpilot.backend.stepupauth.exception.StepUpChallengeNotFoundException;
import com.finpilot.backend.stepupauth.exception.StepUpVerificationFailedException;
import com.finpilot.backend.stepupauth.notification.StepUpAuthNotifier;
import com.finpilot.backend.stepupauth.provider.StepUpChallengeSecret;
import com.finpilot.backend.stepupauth.provider.StepUpVerificationProvider;
import com.finpilot.backend.stepupauth.repository.StepUpChallengeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Implements the AUTH-013 step-up flow: issue a fresh challenge for a sensitive
 * action, verify it, and hand back a short-lived, single-action redeemable grant.
 * Every challenge is brand new per request — nothing here is ever satisfied by data
 * cached from the user's original app login.
 */
@Service
public class StepUpAuthService {

    /** Same fixed validity window used for login OTP, per the ticket's validation rules. */
    static final Duration CHALLENGE_VALIDITY = Duration.ofMinutes(5);

    /** Grace window for a batch of related actions (e.g. review then confirm an export). */
    static final Duration GRACE_WINDOW = Duration.ofMinutes(5);

    private final StepUpChallengeRepository repository;
    private final StepUpAuthNotifier notifier;
    private final Map<StepUpMethod, StepUpVerificationProvider> providers;

    public StepUpAuthService(StepUpChallengeRepository repository, StepUpAuthNotifier notifier,
                              List<StepUpVerificationProvider> providers) {
        this.repository = repository;
        this.notifier = notifier;
        this.providers = providers.stream()
                .collect(Collectors.toMap(StepUpVerificationProvider::method, Function.identity()));
    }

    @Transactional
    public StepUpChallenge initiateChallenge(UUID userId, SensitiveAction action, StepUpMethod method) {
        StepUpVerificationProvider provider = providerFor(method);
        StepUpChallengeSecret secret = provider.issueChallenge(userId);
        Instant now = Instant.now();
        StepUpChallenge challenge = new StepUpChallenge(UUID.randomUUID(), userId, action, method,
                secret.hash(), now, now.plus(CHALLENGE_VALIDITY));
        return repository.save(challenge);
    }

    /**
     * Verifies the user's response and, on success, opens the redeemable grace window.
     * Failure increments the attempt counter; once the budget is exhausted the
     * challenge is locked and a fresh one must be requested (login-OTP-style rate
     * limiting), with a security notification fired as an additional safety signal.
     */
    @Transactional
    public StepUpChallenge verifyChallenge(UUID userId, UUID challengeId, String response) {
        StepUpChallenge challenge = getOwnedChallenge(userId, challengeId);
        Instant now = Instant.now();

        if (challenge.isLockedOut()) {
            throw new StepUpChallengeLockedException(
                    "This step-up challenge has been locked after too many failed attempts");
        }
        if (challenge.isExpired(now)) {
            challenge.markExpired();
            repository.save(challenge);
            throw new StepUpVerificationFailedException("Step-up challenge has expired", 0);
        }

        StepUpVerificationProvider provider = providerFor(challenge.getMethod());
        boolean verified = provider.verify(response, challenge.getChallengeSecretHash());

        if (!verified) {
            challenge.recordFailedAttempt();
            repository.save(challenge);
            if (challenge.isLockedOut()) {
                notifier.notifyStepUpChallengeLocked(userId, challenge.getAction());
                throw new StepUpChallengeLockedException(
                        "Too many failed attempts — this step-up challenge is now locked");
            }
            int remaining = 3 - challenge.getAttemptCount();
            throw new StepUpVerificationFailedException("Incorrect verification code", remaining);
        }

        challenge.markVerified(now, now.plus(GRACE_WINDOW));
        return repository.save(challenge);
    }

    /**
     * Redeems a verified challenge for the given action, consuming it so it cannot be
     * reused for a second action (single-use grant, not a session-wide unlock). Call
     * only immediately before performing the gated action, and never let the action
     * partially execute if this throws.
     */
    @Transactional
    public void redeem(UUID userId, UUID challengeId, SensitiveAction action) {
        StepUpChallenge challenge = getOwnedChallenge(userId, challengeId);
        Instant now = Instant.now();
        if (!challenge.isRedeemableFor(action, now)) {
            throw new StepUpVerificationFailedException(
                    "No valid step-up verification found for this action", 0);
        }
        challenge.consume(now);
        repository.save(challenge);
    }

    public void notifyActionCompleted(UUID userId, SensitiveAction action) {
        notifier.notifySensitiveActionCompleted(userId, action);
    }

    private StepUpChallenge getOwnedChallenge(UUID userId, UUID challengeId) {
        return repository.findByIdAndUserId(challengeId, userId)
                .orElseThrow(() -> new StepUpChallengeNotFoundException(
                        "Step-up challenge not found: " + challengeId));
    }

    private StepUpVerificationProvider providerFor(StepUpMethod method) {
        StepUpVerificationProvider provider = providers.get(method);
        if (provider == null) {
            throw new IllegalStateException("No step-up verification provider registered for " + method);
        }
        return provider;
    }
}
