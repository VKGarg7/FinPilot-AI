package com.finpilot.backend.persona.domain;

/**
 * Tracks whether persona is confidently set, distinct from PersonaSource's "how".
 * NOT_YET_SET is the error-case flag from the ticket: a save failure must never leave
 * onboarding silently proceeding with an undefined persona - it lands here instead,
 * running on the GENERIC default while flagged for an earlier re-evaluation prompt.
 */
public enum PersonaSetStatus {
    CONFIRMED,
    NOT_YET_SET
}
