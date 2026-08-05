package com.finpilot.backend.stepupauth.domain;

/**
 * The fixed list of high-impact actions that always require step-up verification,
 * regardless of how recently the user logged in (AUTH-013). No user-configurable
 * opt-out exists — this enum is the single source of truth for that list.
 */
public enum SensitiveAction {
    UNLINK_ACCOUNT,
    EXPORT_DATA,
    DELETE_ACCOUNT,
    REVEAL_FULL_ACCOUNT_NUMBER,
    CHANGE_CONTACT_DETAILS,
    CHANGE_PAYOUT_DETAILS,
    REVOKE_CONSENT,
    RENEW_CONSENT
}
