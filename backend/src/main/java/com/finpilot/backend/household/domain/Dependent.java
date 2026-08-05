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
 * A linked, non-login profile (e.g. a child) added by a parent/guardian household
 * member — a distinct concept from an adult {@link HouseholdMember}. A dependent has
 * no consent flow of its own since it cannot independently authenticate; its data is
 * entered and managed entirely by the guardian.
 */
@Entity
@Table(name = "household_dependent")
public class Dependent {

    @Id
    private UUID id;

    @Column(name = "household_id", nullable = false)
    private UUID householdId;

    @Column(name = "guardian_user_id", nullable = false)
    private UUID guardianUserId;

    @Column(name = "name", nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "education_stage", nullable = false)
    private DependentEducationStage educationStage;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Dependent() {
    }

    public Dependent(UUID id, UUID householdId, UUID guardianUserId, String name,
                      DependentEducationStage educationStage, Instant createdAt) {
        this.id = id;
        this.householdId = householdId;
        this.guardianUserId = guardianUserId;
        this.name = name;
        this.educationStage = educationStage;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getHouseholdId() {
        return householdId;
    }

    public UUID getGuardianUserId() {
        return guardianUserId;
    }

    public String getName() {
        return name;
    }

    public DependentEducationStage getEducationStage() {
        return educationStage;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void updateEducationStage(DependentEducationStage educationStage) {
        this.educationStage = educationStage;
    }

    public void rename(String name) {
        this.name = name;
    }
}
