package com.finpilot.backend.household.domain;

public enum HouseholdMemberStatus {
    ACTIVE,
    LEFT,

    /** Excluded from any shared view while the underlying account is suspended (ADM-002), until reinstated. */
    SUSPENDED
}
