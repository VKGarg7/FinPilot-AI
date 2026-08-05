package com.finpilot.backend.accountlinking.web;

import com.finpilot.backend.accountlinking.aa.AaFetchFailedException;
import com.finpilot.backend.accountlinking.domain.ConsentGrant;
import com.finpilot.backend.accountlinking.domain.ConsentStatus;
import com.finpilot.backend.accountlinking.domain.LinkedAccount;
import com.finpilot.backend.accountlinking.domain.RevocationReason;
import com.finpilot.backend.accountlinking.dto.ConsentCallbackRequest;
import com.finpilot.backend.accountlinking.dto.ConsentInitiationResponse;
import com.finpilot.backend.accountlinking.dto.InitiateConsentRequest;
import com.finpilot.backend.accountlinking.dto.LinkedAccountResponse;
import com.finpilot.backend.accountlinking.dto.RenewConsentRequest;
import com.finpilot.backend.common.security.CurrentUserProvider;
import com.finpilot.backend.accountlinking.service.ConsentService;
import com.finpilot.backend.accountlinking.service.LinkedAccountService;
import com.finpilot.backend.stepupauth.domain.SensitiveAction;
import com.finpilot.backend.stepupauth.enforcement.RequiresStepUp;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Drives steps 3-5 of the ticket's business flow: consent screen submission, the
 * bank-authentication round trip, and the resulting "Syncing..." -> "Linked" /
 * "Sync failed" transition.
 */
@RestController
@RequestMapping("/api/consents")
public class ConsentController {

    private final ConsentService consentService;
    private final LinkedAccountService linkedAccountService;
    private final CurrentUserProvider currentUserProvider;

    public ConsentController(ConsentService consentService, LinkedAccountService linkedAccountService,
                              CurrentUserProvider currentUserProvider) {
        this.consentService = consentService;
        this.linkedAccountService = linkedAccountService;
        this.currentUserProvider = currentUserProvider;
    }

    @PostMapping
    public ConsentInitiationResponse initiate(@Valid @RequestBody InitiateConsentRequest request) {
        UUID userId = currentUserProvider.getCurrentUserId();
        ConsentService.ConsentInitiationResult result = consentService.initiateConsent(userId, request);
        return new ConsentInitiationResponse(result.consentId(), result.authenticationRedirectUrl());
    }

    /**
     * Callback after the user returns from the bank's own authentication surface.
     * A false {@code authenticationCompleted} means the user backed out — treated as a
     * neutral "try again" outcome, not an error, per the ticket's detailed user flow.
     */
    @PostMapping("/{consentId}/callback")
    public ResponseEntity<?> handleCallback(@PathVariable UUID consentId,
                                             @RequestBody ConsentCallbackRequest callback) {
        UUID userId = currentUserProvider.getCurrentUserId();

        if (!callback.authenticationCompleted()) {
            consentService.abandonConsent(userId, consentId);
            return ResponseEntity.ok(Map.of(
                    "status", "NOT_COMPLETED",
                    "message", "Linking was not completed — try again or link a different account"));
        }

        ConsentGrant consent = consentService.activateConsent(userId, consentId);
        try {
            List<LinkedAccount> linked = linkedAccountService.completeInitialSync(userId, consent);
            return ResponseEntity.ok(linked.stream().map(LinkedAccountResponse::from).toList());
        } catch (AaFetchFailedException ex) {
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(Map.of(
                    "status", "SYNC_FAILED",
                    "message", "We couldn't complete syncing for this bank — please try again"));
        }
    }

    @PostMapping("/{consentId}/renew")
    @RequiresStepUp(SensitiveAction.RENEW_CONSENT)
    public ConsentInitiationResponse renew(@PathVariable UUID consentId, @Valid @RequestBody RenewConsentRequest request) {
        UUID userId = currentUserProvider.getCurrentUserId();
        ConsentGrant renewed = consentService.renewConsent(userId, consentId, request.consentDurationMonths());
        return new ConsentInitiationResponse(renewed.getId(), null);
    }

    @PostMapping("/{consentId}/revoke")
    @RequiresStepUp(SensitiveAction.REVOKE_CONSENT)
    public ResponseEntity<Void> revoke(@PathVariable UUID consentId) {
        UUID userId = currentUserProvider.getCurrentUserId();
        consentService.revokeConsent(userId, consentId, RevocationReason.USER_REVOKED_CONSENT);
        return ResponseEntity.noContent().build();
    }
}
