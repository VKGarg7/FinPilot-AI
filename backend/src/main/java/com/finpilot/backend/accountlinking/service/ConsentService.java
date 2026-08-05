package com.finpilot.backend.accountlinking.service;

import com.finpilot.backend.accountlinking.aa.AaConsentInitiation;
import com.finpilot.backend.accountlinking.aa.AaConsentRequest;
import com.finpilot.backend.accountlinking.aa.AccountAggregatorClient;
import com.finpilot.backend.accountlinking.domain.ConsentGrant;
import com.finpilot.backend.accountlinking.domain.ConsentScope;
import com.finpilot.backend.accountlinking.domain.ConsentStatus;
import com.finpilot.backend.accountlinking.domain.RevocationReason;
import com.finpilot.backend.accountlinking.dto.InitiateConsentRequest;
import com.finpilot.backend.accountlinking.exception.ConsentNotRenewableException;
import com.finpilot.backend.accountlinking.exception.ResourceNotFoundException;
import com.finpilot.backend.accountlinking.exception.UnsupportedInstitutionException;
import com.finpilot.backend.accountlinking.institution.InstitutionCatalog;
import com.finpilot.backend.accountlinking.repository.ConsentGrantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
public class ConsentService {

    public static final int RENEWAL_WINDOW_DAYS = 30;

    private final ConsentGrantRepository consentGrantRepository;
    private final InstitutionCatalog institutionCatalog;
    private final AccountAggregatorClient aaClient;

    public ConsentService(ConsentGrantRepository consentGrantRepository, InstitutionCatalog institutionCatalog,
                           AccountAggregatorClient aaClient) {
        this.consentGrantRepository = consentGrantRepository;
        this.institutionCatalog = institutionCatalog;
        this.aaClient = aaClient;
    }

    @Transactional
    public ConsentInitiationResult initiateConsent(UUID userId, InitiateConsentRequest request) {
        if (!institutionCatalog.isSupported(request.institutionId())) {
            throw new UnsupportedInstitutionException(request.institutionId());
        }

        PendingConsent pending = createPendingConsent(userId, request.institutionId(), request.scope(),
                request.lookbackPeriodMonths(), request.consentDurationMonths(), null);
        return new ConsentInitiationResult(pending.consent().getId(), pending.initiation().authenticationRedirectUrl());
    }

    @Transactional
    public ConsentGrant activateConsent(UUID userId, UUID consentId) {
        ConsentGrant consent = getOwnedConsent(userId, consentId);
        consent.markActive(consent.getAaConsentHandle());
        return consentGrantRepository.save(consent);
    }

    @Transactional
    public void abandonConsent(UUID userId, UUID consentId) {
        ConsentGrant consent = getOwnedConsent(userId, consentId);
        if (consent.getStatus() == ConsentStatus.PENDING) {
            consent.revoke(Instant.now(), RevocationReason.USER_REVOKED_CONSENT);
            consentGrantRepository.save(consent);
        }
    }

    @Transactional
    public ConsentGrant renewConsent(UUID userId, UUID consentId, int consentDurationMonths) {
        ConsentGrant current = getOwnedConsent(userId, consentId);
        Instant now = Instant.now();
        if (!current.isWithinRenewalWindow(now, RENEWAL_WINDOW_DAYS) && current.getStatus() != ConsentStatus.EXPIRED) {
            throw new ConsentNotRenewableException(
                    "Consent can only be renewed starting " + RENEWAL_WINDOW_DAYS + " days before expiry");
        }

        ConsentGrant renewed = createPendingConsent(userId, current.getInstitutionId(), current.getScope(),
                current.getLookbackPeriodMonths(), consentDurationMonths, current.getId()).consent();

        current.supersede(now);
        consentGrantRepository.save(current);

        return renewed;
    }

    @Transactional
    public void revokeConsent(UUID userId, UUID consentId, RevocationReason reason) {
        ConsentGrant consent = getOwnedConsent(userId, consentId);
        aaClient.revokeConsent(consent.getAaConsentHandle());
        consent.revoke(Instant.now(), reason);
        consentGrantRepository.save(consent);
    }

    /**
     * Shared consent-creation path used by both initial linking and renewal: builds the
     * AA request, initiates it, and persists a PENDING ConsentGrant. Returns both the
     * persisted grant and the AA initiation so callers can surface the redirect URL.
     */
    private PendingConsent createPendingConsent(UUID userId, String institutionId, ConsentScope scope,
                                                 int lookbackPeriodMonths, int consentDurationMonths, UUID supersededBy) {
        Instant now = Instant.now();
        AaConsentRequest aaRequest = new AaConsentRequest(userId, institutionId, scope,
                lookbackPeriodMonths, consentDurationMonths);
        AaConsentInitiation initiation = aaClient.initiateConsent(aaRequest);

        ConsentGrant consent = new ConsentGrant(UUID.randomUUID(), userId, institutionId,
                scope, lookbackPeriodMonths, now,
                now.plus(consentDurationMonths * 30L, ChronoUnit.DAYS),
                ConsentStatus.PENDING, initiation.aaConsentHandle(), supersededBy);
        consentGrantRepository.save(consent);
        return new PendingConsent(consent, initiation);
    }

    public ConsentGrant getOwnedConsent(UUID userId, UUID consentId) {
        return consentGrantRepository.findByIdAndUserId(consentId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Consent not found: " + consentId));
    }

    private record PendingConsent(ConsentGrant consent, AaConsentInitiation initiation) {
    }

    public record ConsentInitiationResult(UUID consentId, String authenticationRedirectUrl) {
    }
}