package com.finpilot.backend.accountlinking.domain;

public enum LinkedAccountStatus {
    SYNCING,
    LINKED,
    SYNC_FAILED,
    EXPIRED,
    TEMPORARILY_UNAVAILABLE,
    UNLINKED
}
