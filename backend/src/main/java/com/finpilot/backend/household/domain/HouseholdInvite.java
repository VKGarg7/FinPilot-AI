package com.finpilot.backend.household.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * An invite from one household member to another user, pending that user's own
 * separate acceptance. One member can never unilaterally pull in another's data by
 * sending an invite alone — acceptance here only creates membership; it grants no data
 * visibility until the invitee separately completes {@link SharingConsent}.
 */
@Entity
@Table(name = "household_invite")
public class HouseholdInvite {

    @Id
    private UUID id;

    @Column(name = "household_id", nullable = false)
    private UUID householdId;

    @Column(name = "invited_by_user_id", nullable = false)
    private UUID invitedByUserId;

    /** Null until the invite is accepted by an existing account, or resolved during new-user sign-up. */
    @Column(name = "invited_user_id")
    private UUID invitedUserId;

    @Column(name = "invited_contact", nullable = false)
    private String invitedContact;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private HouseholdInviteStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    @Column(name = "reminder_sent_at")
    private Instant reminderSentAt;

    protected HouseholdInvite() {
    }

    public HouseholdInvite(UUID id, UUID householdId, UUID invitedByUserId, String invitedContact,
                            Instant createdAt, Instant expiresAt) {
        this.id = id;
        this.householdId = householdId;
        this.invitedByUserId = invitedByUserId;
        this.invitedContact = invitedContact;
        this.status = HouseholdInviteStatus.PENDING;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getHouseholdId() {
        return householdId;
    }

    public UUID getInvitedByUserId() {
        return invitedByUserId;
    }

    public UUID getInvitedUserId() {
        return invitedUserId;
    }

    public String getInvitedContact() {
        return invitedContact;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public HouseholdInviteStatus getStatus() {
        return status;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public Instant getReminderSentAt() {
        return reminderSentAt;
    }

    public boolean isExpired(Instant now) {
        return status == HouseholdInviteStatus.PENDING && now.isAfter(expiresAt);
    }

    public boolean isPending() {
        return status == HouseholdInviteStatus.PENDING;
    }

    public void accept(UUID invitedUserId, Instant now) {
        this.invitedUserId = invitedUserId;
        this.status = HouseholdInviteStatus.ACCEPTED;
        this.resolvedAt = now;
    }

    public void decline(Instant now) {
        this.status = HouseholdInviteStatus.DECLINED;
        this.resolvedAt = now;
    }

    public void expire(Instant now) {
        this.status = HouseholdInviteStatus.EXPIRED;
        this.resolvedAt = now;
    }

    /** At most one reminder beyond the original invite, per the ticket's failure scenario. */
    public boolean canSendReminder(Instant now) {
        return isPending() && reminderSentAt == null && !isExpired(now);
    }

    public void markReminderSent(Instant now) {
        this.reminderSentAt = now;
    }
}
