package com.finpilot.backend.persona.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "user_profile")
public class UserProfile {

    public static final Duration REEVALUATION_INTERVAL = Duration.ofDays(182);
    private static final Duration EARLY_REEVALUATION_INTERVAL = Duration.ofDays(14);

    @Id
    @Column(name = "user_id")
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "persona", nullable = false)
    private Persona persona;

    @Enumerated(EnumType.STRING)
    @Column(name = "persona_source", nullable = false)
    private PersonaSource personaSource;

    @Enumerated(EnumType.STRING)
    @Column(name = "persona_set_status", nullable = false)
    private PersonaSetStatus personaSetStatus;

    @Column(name = "persona_confirmed_at", nullable = false)
    private Instant personaConfirmedAt;

    @Column(name = "next_reevaluation_due_at", nullable = false)
    private Instant nextReevaluationDueAt;

    protected UserProfile() {
    }

    private UserProfile(UUID userId, Persona persona, PersonaSource personaSource,
                         PersonaSetStatus personaSetStatus, Instant now) {
        this.userId = userId;
        this.persona = persona;
        this.personaSource = personaSource;
        this.personaSetStatus = personaSetStatus;
        this.personaConfirmedAt = now;
        this.nextReevaluationDueAt = now.plus(REEVALUATION_INTERVAL);
    }

    public static UserProfile userSelected(UUID userId, Persona persona, Instant now) {
        return new UserProfile(userId, persona, PersonaSource.USER_SELECTED, PersonaSetStatus.CONFIRMED, now);
    }

    public static UserProfile skippedDefault(UUID userId, Instant now) {
        return new UserProfile(userId, Persona.GENERIC, PersonaSource.SKIPPED_DEFAULT, PersonaSetStatus.CONFIRMED,
                now);
    }

    /**
     * Safe fallback when persona fails to save during onboarding: proceeds on the
     * generic default rather than leaving persona undefined, but flags itself so the
     * re-evaluation prompt surfaces sooner (see reevaluationDueAt below).
     */
    public static UserProfile systemFallback(UUID userId, Instant now) {
        UserProfile profile = new UserProfile(userId, Persona.GENERIC, PersonaSource.SYSTEM_FALLBACK,
                PersonaSetStatus.NOT_YET_SET, now);
        profile.nextReevaluationDueAt = now.plus(EARLY_REEVALUATION_INTERVAL);
        return profile;
    }

    public UUID getUserId() {
        return userId;
    }

    public Persona getPersona() {
        return persona;
    }

    public PersonaSource getPersonaSource() {
        return personaSource;
    }

    public PersonaSetStatus getPersonaSetStatus() {
        return personaSetStatus;
    }

    public Instant getPersonaConfirmedAt() {
        return personaConfirmedAt;
    }

    public Instant getNextReevaluationDueAt() {
        return nextReevaluationDueAt;
    }

    /** User explicitly changes persona in Settings - takes effect immediately, resets the interval. */
    public void changePersona(Persona newPersona, Instant now) {
        this.persona = newPersona;
        this.personaSource = PersonaSource.USER_SELECTED;
        this.personaSetStatus = PersonaSetStatus.CONFIRMED;
        this.personaConfirmedAt = now;
        this.nextReevaluationDueAt = now.plus(REEVALUATION_INTERVAL);
    }

    /** "Still feels like you?" prompt confirmed as-is: same persona, interval resets. */
    public void confirmPersonaUnchanged(Instant now) {
        this.personaConfirmedAt = now;
        this.nextReevaluationDueAt = now.plus(REEVALUATION_INTERVAL);
    }

    /** Dismissing the prompt without deciding defers the next prompt by the same interval. */
    public void deferReevaluation(Instant now) {
        this.nextReevaluationDueAt = now.plus(REEVALUATION_INTERVAL);
    }

    /** A detected major life event (marital status change, income-shift signal) pulls the prompt forward. */
    public void triggerLifeEventReevaluation(Instant now) {
        this.nextReevaluationDueAt = now;
    }

    public boolean isReevaluationDue(Instant now) {
        return !nextReevaluationDueAt.isAfter(now);
    }

    /**
     * At most once per interval: due date only moves forward via confirm/defer/change,
     * so once shown it naturally won't be due again until the next interval elapses.
     */
    public boolean shouldShowReevaluationPrompt(Instant now) {
        return isReevaluationDue(now);
    }
}
