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
@Table(name = "consent_grant")
public class ConsentGrant {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "institution_id", nullable = false)
    private String institutionId;

    @Enumerated(EnumType.STRING)
    @Column(name = "scope", nullable = false)
    private ConsentScope scope;

    @Column(name = "lookback_period_months", nullable = false)
    private Integer lookbackPeriodMonths;

    @Column(name = "granted_at", nullable = false)
    private Instant grantedAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "revocation_reason")
    private RevocationReason revocationReason;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ConsentStatus status;

    @Column(name = "aa_consent_handle")
    private String aaConsentHandle;

    @Column(name = "supersedes_consent_id")
    private UUID supersedesConsentId;

    protected ConsentGrant() {
    }

    public ConsentGrant(UUID id, UUID userId, String institutionId, ConsentScope scope,
                         Integer lookbackPeriodMonths, Instant grantedAt, Instant expiresAt,
                         ConsentStatus status, String aaConsentHandle, UUID supersedesConsentId) {
        this.id = id;
        this.userId = userId;
        this.institutionId = institutionId;
        this.scope = scope;
        this.lookbackPeriodMonths = lookbackPeriodMonths;
        this.grantedAt = grantedAt;
        this.expiresAt = expiresAt;
        this.status = status;
        this.aaConsentHandle = aaConsentHandle;
        this.supersedesConsentId = supersedesConsentId;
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

    public ConsentScope getScope() {
        return scope;
    }

    public Integer getLookbackPeriodMonths() {
        return lookbackPeriodMonths;
    }

    public Instant getGrantedAt() {
        return grantedAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public Instant getRevokedAt() {
        return revokedAt;
    }

    public RevocationReason getRevocationReason() {
        return revocationReason;
    }

    public ConsentStatus getStatus() {
        return status;
    }

    public String getAaConsentHandle() {
        return aaConsentHandle;
    }

    public UUID getSupersedesConsentId() {
        return supersedesConsentId;
    }

    public void markActive(String aaConsentHandle) {
        this.status = ConsentStatus.ACTIVE;
        this.aaConsentHandle = aaConsentHandle;
    }

    public void revoke(Instant at, RevocationReason reason) {
        this.status = ConsentStatus.REVOKED;
        this.revokedAt = at;
        this.revocationReason = reason;
    }

    public void expire() {
        this.status = ConsentStatus.EXPIRED;
    }

    public void supersede(Instant at) {
        this.status = ConsentStatus.SUPERSEDED;
        this.revokedAt = at;
        this.revocationReason = RevocationReason.SUPERSEDED_BY_RENEWAL;
    }

    public boolean isWithinRenewalWindow(Instant now, int daysBeforeExpiry) {
        return status == ConsentStatus.ACTIVE
                && !expiresAt.isBefore(now)
                && expiresAt.isBefore(now.plus(java.time.Duration.ofDays(daysBeforeExpiry)));
    }

    public boolean isExpired(Instant now) {
        return status == ConsentStatus.ACTIVE && expiresAt.isBefore(now);
    }
}
