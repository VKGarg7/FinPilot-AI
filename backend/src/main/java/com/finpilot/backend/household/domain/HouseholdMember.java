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
 * An adult member's membership record in a household — distinct from a
 * {@link Dependent}, which has no login and no consent of its own. Leaving is always
 * available with no restriction (business rule) and takes effect immediately.
 */
@Entity
@Table(name = "household_member")
public class HouseholdMember {

    @Id
    private UUID id;

    @Column(name = "household_id", nullable = false)
    private UUID householdId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private HouseholdMemberStatus status;

    @Column(name = "joined_at", nullable = false)
    private Instant joinedAt;

    @Column(name = "left_at")
    private Instant leftAt;

    protected HouseholdMember() {
    }

    public HouseholdMember(UUID id, UUID householdId, UUID userId, Instant joinedAt) {
        this.id = id;
        this.householdId = householdId;
        this.userId = userId;
        this.status = HouseholdMemberStatus.ACTIVE;
        this.joinedAt = joinedAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getHouseholdId() {
        return householdId;
    }

    public UUID getUserId() {
        return userId;
    }

    public HouseholdMemberStatus getStatus() {
        return status;
    }

    public Instant getJoinedAt() {
        return joinedAt;
    }

    public Instant getLeftAt() {
        return leftAt;
    }

    public boolean isActive() {
        return status == HouseholdMemberStatus.ACTIVE;
    }

    public void leave(Instant now) {
        this.status = HouseholdMemberStatus.LEFT;
        this.leftAt = now;
    }

    /** Immediately excludes this member's data from any shared view, per the account-suspension error case. */
    public void suspend() {
        this.status = HouseholdMemberStatus.SUSPENDED;
    }

    public void reinstate() {
        this.status = HouseholdMemberStatus.ACTIVE;
    }
}
