package com.finpilot.backend.accountlinking.web;

import com.finpilot.backend.accountlinking.domain.ConsentGrant;
import com.finpilot.backend.accountlinking.domain.LinkedAccount;
import com.finpilot.backend.accountlinking.dto.LinkedAccountDetailResponse;
import com.finpilot.backend.accountlinking.dto.LinkedAccountResponse;
import com.finpilot.backend.common.security.CurrentUserProvider;
import com.finpilot.backend.accountlinking.service.ConsentService;
import com.finpilot.backend.accountlinking.service.LinkedAccountService;
import com.finpilot.backend.stepupauth.domain.SensitiveAction;
import com.finpilot.backend.stepupauth.enforcement.RequiresStepUp;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * The Linked Accounts list and per-account management surface (Settings entry point B,
 * and the card/detail views described in the ticket). Every lookup is scoped to the
 * authenticated user's own accounts — never another household member's.
 */
@RestController
@RequestMapping("/api/linked-accounts")
public class LinkedAccountController {

    private final LinkedAccountService linkedAccountService;
    private final ConsentService consentService;
    private final CurrentUserProvider currentUserProvider;

    public LinkedAccountController(LinkedAccountService linkedAccountService, ConsentService consentService,
                                    CurrentUserProvider currentUserProvider) {
        this.linkedAccountService = linkedAccountService;
        this.consentService = consentService;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping
    public List<LinkedAccountResponse> list() {
        UUID userId = currentUserProvider.getCurrentUserId();
        return linkedAccountService.listForUser(userId).stream()
                .map(LinkedAccountResponse::from)
                .toList();
    }

    @GetMapping("/{accountId}")
    public LinkedAccountDetailResponse detail(@PathVariable UUID accountId) {
        UUID userId = currentUserProvider.getCurrentUserId();
        LinkedAccount account = linkedAccountService.getOwnedAccount(userId, accountId);
        ConsentGrant consent = linkedAccountService.getConsentFor(account);
        boolean renewalAvailable = consent.isWithinRenewalWindow(Instant.now(), ConsentService.RENEWAL_WINDOW_DAYS)
                || consent.getStatus().name().equals("EXPIRED");
        return LinkedAccountDetailResponse.from(account, consent, renewalAvailable);
    }

    @PostMapping("/{accountId}/retry-sync")
    public LinkedAccountResponse retrySync(@PathVariable UUID accountId) {
        UUID userId = currentUserProvider.getCurrentUserId();
        return LinkedAccountResponse.from(linkedAccountService.retrySync(userId, accountId));
    }

    @DeleteMapping("/{accountId}")
    @RequiresStepUp(SensitiveAction.UNLINK_ACCOUNT)
    public ResponseEntity<Void> unlink(@PathVariable UUID accountId) {
        UUID userId = currentUserProvider.getCurrentUserId();
        linkedAccountService.unlink(userId, accountId);
        return ResponseEntity.noContent().build();
    }
}
