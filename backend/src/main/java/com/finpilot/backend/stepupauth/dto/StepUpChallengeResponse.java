package com.finpilot.backend.stepupauth.dto;

import com.finpilot.backend.stepupauth.domain.SensitiveAction;
import com.finpilot.backend.stepupauth.domain.StepUpChallenge;
import com.finpilot.backend.stepupauth.domain.StepUpMethod;

import java.time.Instant;
import java.util.UUID;

public record StepUpChallengeResponse(
        UUID challengeId,
        SensitiveAction action,
        StepUpMethod method,
        Instant expiresAt,
        String promptMessage) {

    public static StepUpChallengeResponse from(StepUpChallenge challenge) {
        return new StepUpChallengeResponse(
                challenge.getId(),
                challenge.getAction(),
                challenge.getMethod(),
                challenge.getExpiresAt(),
                promptFor(challenge.getAction()));
    }

    private static String promptFor(SensitiveAction action) {
        return switch (action) {
            case UNLINK_ACCOUNT -> "Confirm it's you — you're about to unlink an account";
            case EXPORT_DATA -> "Confirm it's you — you're about to export your data";
            case DELETE_ACCOUNT -> "Confirm it's you — you're about to delete your account";
            case REVEAL_FULL_ACCOUNT_NUMBER -> "Confirm it's you — you're about to reveal a full account number";
            case CHANGE_CONTACT_DETAILS -> "Confirm it's you — you're about to change your contact details";
            case CHANGE_PAYOUT_DETAILS -> "Confirm it's you — you're about to change your payout details";
            case REVOKE_CONSENT -> "Confirm it's you — you're about to revoke a data-sharing consent";
            case RENEW_CONSENT -> "Confirm it's you — you're about to renew a data-sharing consent";
        };
    }
}
