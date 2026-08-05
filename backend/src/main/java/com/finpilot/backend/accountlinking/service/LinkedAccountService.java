package com.finpilot.backend.accountlinking.service;

import com.finpilot.backend.accountlinking.aa.AaFetchFailedException;
import com.finpilot.backend.accountlinking.aa.AaFetchedAccount;
import com.finpilot.backend.accountlinking.aa.AccountAggregatorClient;
import com.finpilot.backend.accountlinking.domain.ConsentGrant;
import com.finpilot.backend.accountlinking.domain.ConsentStatus;
import com.finpilot.backend.accountlinking.domain.LinkedAccount;
import com.finpilot.backend.accountlinking.domain.LinkedAccountStatus;
import com.finpilot.backend.accountlinking.domain.RevocationReason;
import com.finpilot.backend.accountlinking.exception.DuplicateAccountLinkException;
import com.finpilot.backend.accountlinking.exception.ResourceNotFoundException;
import com.finpilot.backend.accountlinking.insight.InitialInsightTrigger;
import com.finpilot.backend.accountlinking.notification.AccountLinkingNotifier;
import com.finpilot.backend.accountlinking.repository.ConsentGrantRepository;
import com.finpilot.backend.accountlinking.repository.LinkedAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class LinkedAccountService {

    private final LinkedAccountRepository linkedAccountRepository;
    private final ConsentGrantRepository consentGrantRepository;
    private final AccountAggregatorClient aaClient;
    private final AccountLinkingNotifier notifier;
    private final InitialInsightTrigger insightTrigger;

    public LinkedAccountService(LinkedAccountRepository linkedAccountRepository,
                                 ConsentGrantRepository consentGrantRepository, AccountAggregatorClient aaClient,
                                 AccountLinkingNotifier notifier, InitialInsightTrigger insightTrigger) {
        this.linkedAccountRepository = linkedAccountRepository;
        this.consentGrantRepository = consentGrantRepository;
        this.aaClient = aaClient;
        this.notifier = notifier;
        this.insightTrigger = insightTrigger;
    }

    public List<LinkedAccount> listForUser(UUID userId) {
        return linkedAccountRepository.findByUserId(userId);
    }

    public LinkedAccount getOwnedAccount(UUID userId, UUID accountId) {
        return linkedAccountRepository.findByIdAndUserId(accountId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Linked account not found: " + accountId));
    }

    public ConsentGrant getConsentFor(LinkedAccount account) {
        return consentGrantRepository.findById(account.getConsentGrantId())
                .orElseThrow(() -> new ResourceNotFoundException("Consent not found for linked account"));
    }

    /**
     * Performs the initial data pull for a fulfilled consent and materializes linked
     * accounts, blocking duplicates by account fingerprint per user.
     */
    @Transactional
    public List<LinkedAccount> completeInitialSync(UUID userId, ConsentGrant consent) {
        List<AaFetchedAccount> fetched;
        try {
            fetched = aaClient.fetchInitialAccounts(consent.getAaConsentHandle());
        } catch (AaFetchFailedException ex) {
            notifier.notifySyncFailed(userId, consent.getInstitutionId());
            throw ex;
        }

        List<LinkedAccount> result = new java.util.ArrayList<>();
        for (AaFetchedAccount af : fetched) {
            Optional<LinkedAccount> existing =
                    linkedAccountRepository.findByUserIdAndAccountFingerprint(userId, af.accountFingerprint());
            if (existing.isPresent() && existing.get().getStatus() != LinkedAccountStatus.UNLINKED) {
                throw new DuplicateAccountLinkException(existing.get().getId());
            }

            LinkedAccount account;
            if (existing.isPresent()) {
                account = existing.get();
                account.reactivate(consent.getId());
            } else {
                account = new LinkedAccount(UUID.randomUUID(), userId, consent.getInstitutionId(), consent.getId(),
                        af.accountFingerprint(), af.maskedAccountNumber(), af.accountType(), Instant.now());
            }
            account.markSyncSucceeded(Instant.now());
            linkedAccountRepository.save(account);
            result.add(account);

            notifier.notifyAccountLinked(userId, consent.getInstitutionId());
            insightTrigger.triggerInitialInsight(userId, account.getId());
        }
        return result;
    }

    @Transactional
    public LinkedAccount retrySync(UUID userId, UUID accountId) {
        LinkedAccount account = getOwnedAccount(userId, accountId);
        ConsentGrant consent = getConsentFor(account);
        try {
            List<AaFetchedAccount> fetched = aaClient.fetchInitialAccounts(consent.getAaConsentHandle());
            if (!fetched.isEmpty()) {
                account.markSyncSucceeded(Instant.now());
            }
        } catch (AaFetchFailedException ex) {
            account.markSyncFailed();
            notifier.notifySyncFailed(userId, account.getInstitutionId());
        }
        return linkedAccountRepository.save(account);
    }

    @Transactional
    public void unlink(UUID userId, UUID accountId) {
        LinkedAccount account = getOwnedAccount(userId, accountId);
        account.unlink(Instant.now());
        linkedAccountRepository.save(account);

        ConsentGrant consent = getConsentFor(account);
        if (consent.getStatus() == ConsentStatus.ACTIVE) {
            consent.revoke(Instant.now(), RevocationReason.USER_UNLINKED);
            consentGrantRepository.save(consent);
        }
    }

    public Optional<LinkedAccount> findDuplicate(UUID userId, String accountFingerprint) {
        return linkedAccountRepository.findByUserIdAndAccountFingerprint(userId, accountFingerprint)
                .filter(a -> a.getStatus() != LinkedAccountStatus.UNLINKED);
    }
}
