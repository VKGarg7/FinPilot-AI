package com.finpilot.backend.accountlinking.domain;

public enum RevocationReason {
    USER_UNLINKED,
    USER_REVOKED_CONSENT,
    SUPERSEDED_BY_RENEWAL,
    EXPIRED_WITHOUT_RENEWAL
}
