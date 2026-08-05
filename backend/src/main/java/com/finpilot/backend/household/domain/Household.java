package com.finpilot.backend.household.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * The container a household invite creates on first acceptance. There is no
 * administrator/master account with override power over another adult member's data —
 * {@code createdByUserId} only identifies who initiated it, it grants no special
 * visibility rights (those are governed entirely by each member's own SharingConsent).
 */
@Entity
@Table(name = "household")
public class Household {

    @Id
    private UUID id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "created_by_user_id", nullable = false)
    private UUID createdByUserId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Household() {
    }

    public Household(UUID id, String name, UUID createdByUserId, Instant createdAt) {
        this.id = id;
        this.name = name;
        this.createdByUserId = createdByUserId;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public UUID getCreatedByUserId() {
        return createdByUserId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void rename(String name) {
        this.name = name;
    }
}
