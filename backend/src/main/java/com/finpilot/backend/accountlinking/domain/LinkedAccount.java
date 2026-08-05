package com.finpilot.backend.accountlinking.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "linked_account")
public class LinkedAccount {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "institution_id", nullable = false)
    private String institutionId;

    @Column(name = "consent_grant_id", nullable = false)
    private UUID consentGrantId;

    @Column(name = "account_fingerprint", nullable = false)
    private String accountFingerprint;

    @Column(name = "masked_account_number", nullable = false)
    private String maskedAccountNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", nullable = false)
    private AccountType accountType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private LinkedAccountStatus status;

    @Column(name = "last_synced_at")
    private Instant lastSyncedAt;

    @Column(name = "linked_at", nullable = false)
    private Instant linkedAt;

    @Column(name = "unlinked_at")
    private Instant unlinkedAt;

    protected LinkedAccount() {
    }

    public LinkedAccount(UUID id, UUID userId, String institutionId, UUID consentGrantId,
                          String accountFingerprint, String maskedAccountNumber, AccountType accountType,
                          Instant linkedAt) {
        this.id = id;
        this.userId = userId;
        this.institutionId = institutionId;
        this.consentGrantId = consentGrantId;
        this.accountFingerprint = accountFingerprint;
        this.maskedAccountNumber = maskedAccountNumber;
        this.accountType = accountType;
        this.status = LinkedAccountStatus.SYNCING;
        this.linkedAt = linkedAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getInstitutionId() {
        return institutionId;
    }

    public UUID getConsentGrantId() {
        return consentGrantId;
    }

    public String getAccountFingerprint() {
        return accountFingerprint;
    }

    public String getMaskedAccountNumber() {
        return maskedAccountNumber;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public LinkedAccountStatus getStatus() {
        return status;
    }

    public Instant getLastSyncedAt() {
        return lastSyncedAt;
    }

    public Instant getLinkedAt() {
        return linkedAt;
    }

    public Instant getUnlinkedAt() {
        return unlinkedAt;
    }

    public void markSyncSucceeded(Instant at) {
        this.status = LinkedAccountStatus.LINKED;
        this.lastSyncedAt = at;
    }

    public void markSyncFailed() {
        this.status = LinkedAccountStatus.SYNC_FAILED;
    }

    public void markExpired() {
        this.status = LinkedAccountStatus.EXPIRED;
    }

    public void markTemporarilyUnavailable() {
        this.status = LinkedAccountStatus.TEMPORARILY_UNAVAILABLE;
    }

    public void reactivate(UUID newConsentGrantId) {
        this.consentGrantId = newConsentGrantId;
        this.status = LinkedAccountStatus.SYNCING;
    }

    public void unlink(Instant at) {
        this.status = LinkedAccountStatus.UNLINKED;
        this.unlinkedAt = at;
    }
}
