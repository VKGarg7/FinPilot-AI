package com.finpilot.backend.accountlinking.service;

import com.finpilot.backend.accountlinking.domain.ConsentGrant;
import com.finpilot.backend.accountlinking.domain.ConsentStatus;
import com.finpilot.backend.accountlinking.domain.LinkedAccount;
import com.finpilot.backend.accountlinking.notification.AccountLinkingNotifier;
import com.finpilot.backend.accountlinking.repository.ConsentGrantRepository;
import com.finpilot.backend.accountlinking.repository.LinkedAccountRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * Drives the two proactive consent-lifecycle rules from the ticket: a renewal
 * reminder starting 30 days before expiry, and moving accounts to "Expired" (not
 * deleting historical data) once consent lapses without renewal.
 */
@Component
public class ConsentExpiryScheduler {

    private static final int RENEWAL_WINDOW_DAYS = ConsentService.RENEWAL_WINDOW_DAYS;

    private final ConsentGrantRepository consentGrantRepository;
    private final LinkedAccountRepository linkedAccountRepository;
    private final AccountLinkingNotifier notifier;

    public ConsentExpiryScheduler(ConsentGrantRepository consentGrantRepository,
                                   LinkedAccountRepository linkedAccountRepository,
                                   AccountLinkingNotifier notifier) {
        this.consentGrantRepository = consentGrantRepository;
        this.linkedAccountRepository = linkedAccountRepository;
        this.notifier = notifier;
    }

    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void runExpiryLifecycle() {
        Instant now = Instant.now();
        List<ConsentGrant> active = consentGrantRepository.findByStatus(ConsentStatus.ACTIVE);

        for (ConsentGrant consent : active) {
            if (consent.isExpired(now)) {
                expireConsentAndAccounts(consent);
            } else if (consent.isWithinRenewalWindow(now, RENEWAL_WINDOW_DAYS)) {
                notifier.notifyConsentExpiringSoon(consent.getUserId(), consent.getInstitutionId(),
                        consent.getExpiresAt());
            }
        }
    }

    private void expireConsentAndAccounts(ConsentGrant consent) {
        consent.expire();
        consentGrantRepository.save(consent);

        for (LinkedAccount account : linkedAccountRepository.findByConsentGrantId(consent.getId())) {
            account.markExpired();
            linkedAccountRepository.save(account);
        }

        notifier.notifyConsentExpired(consent.getUserId(), consent.getInstitutionId());
    }
}
