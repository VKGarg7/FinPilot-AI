package com.finpilot.backend.household.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;
import java.util.UUID;

/**
 * One member's grant (or non-grant) of a single {@link DataCategory} into their
 * household's shared view. Sharing is opt-in and per-category — granting one category
 * never implies another (permission rule) — and there is exactly one row per
 * (member, category), so a revision always overwrites the prior scope atomically
 * rather than requiring the caller to reconcile a partial update.
 */
@Entity
@Table(name = "household_sharing_consent",
        uniqueConstraints = @UniqueConstraint(columnNames = {"household_member_id", "category"}))
public class SharingConsent {

    @Id
    private UUID id;

    @Column(name = "household_member_id", nullable = false)
    private UUID householdMemberId;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    private DataCategory category;

    @Column(name = "granted", nullable = false)
    private boolean granted;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected SharingConsent() {
    }

    public SharingConsent(UUID id, UUID householdMemberId, DataCategory category, boolean granted, Instant updatedAt) {
        this.id = id;
        this.householdMemberId = householdMemberId;
        this.category = category;
        this.granted = granted;
        this.updatedAt = updatedAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getHouseholdMemberId() {
        return householdMemberId;
    }

    public DataCategory getCategory() {
        return category;
    }

    public boolean isGranted() {
        return granted;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    /**
     * Overwrites the scope for this category atomically. Callers must persist this
     * change transactionally and never leave a category in an undefined state on
     * failure — the caller's transaction rolling back naturally retains the last
     * successfully saved value, per the ticket's error-case rule.
     */
    public void revise(boolean granted, Instant now) {
        this.granted = granted;
        this.updatedAt = now;
    }
}
