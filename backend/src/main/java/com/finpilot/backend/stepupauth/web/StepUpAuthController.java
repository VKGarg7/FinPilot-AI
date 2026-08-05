package com.finpilot.backend.stepupauth.web;

import com.finpilot.backend.common.security.CurrentUserProvider;
import com.finpilot.backend.stepupauth.domain.StepUpChallenge;
import com.finpilot.backend.stepupauth.dto.InitiateStepUpRequest;
import com.finpilot.backend.stepupauth.dto.StepUpChallengeResponse;
import com.finpilot.backend.stepupauth.dto.StepUpTokenResponse;
import com.finpilot.backend.stepupauth.dto.VerifyStepUpRequest;
import com.finpilot.backend.stepupauth.service.StepUpAuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Presents and verifies the step-up challenge described in the ticket's business flow:
 * a lightweight modal (not a full-screen redirect) shown at the moment of a sensitive
 * action, offering biometric re-confirmation with OTP/password fallback.
 */
@RestController
@RequestMapping("/api/step-up")
public class StepUpAuthController {

    private final StepUpAuthService stepUpAuthService;
    private final CurrentUserProvider currentUserProvider;

    public StepUpAuthController(StepUpAuthService stepUpAuthService, CurrentUserProvider currentUserProvider) {
        this.stepUpAuthService = stepUpAuthService;
        this.currentUserProvider = currentUserProvider;
    }

    @PostMapping
    public StepUpChallengeResponse initiate(@Valid @RequestBody InitiateStepUpRequest request) {
        UUID userId = currentUserProvider.getCurrentUserId();
        StepUpChallenge challenge =
                stepUpAuthService.initiateChallenge(userId, request.action(), request.method());
        return StepUpChallengeResponse.from(challenge);
    }

    @PostMapping("/{challengeId}/verify")
    public StepUpTokenResponse verify(@PathVariable UUID challengeId, @Valid @RequestBody VerifyStepUpRequest request) {
        UUID userId = currentUserProvider.getCurrentUserId();
        StepUpChallenge challenge = stepUpAuthService.verifyChallenge(userId, challengeId, request.response());
        return new StepUpTokenResponse(challenge.getId(), challenge.getGraceExpiresAt());
    }
}
