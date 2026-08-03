CREATE TABLE consent_grant (
    id                      UUID PRIMARY KEY,
    user_id                 UUID NOT NULL,
    institution_id          VARCHAR(100) NOT NULL,
    scope                   VARCHAR(30) NOT NULL,
    lookback_period_months  INTEGER NOT NULL,
    granted_at              TIMESTAMP NOT NULL,
    expires_at              TIMESTAMP NOT NULL,
    revoked_at              TIMESTAMP,
    revocation_reason       VARCHAR(50),
    status                  VARCHAR(20) NOT NULL,
    aa_consent_handle       VARCHAR(200),
    supersedes_consent_id   UUID
);

CREATE TABLE linked_account (
    id                      UUID PRIMARY KEY,
    user_id                 UUID NOT NULL,
    institution_id          VARCHAR(100) NOT NULL,
    consent_grant_id        UUID NOT NULL REFERENCES consent_grant(id),
    account_fingerprint     VARCHAR(200) NOT NULL,
    masked_account_number   VARCHAR(20) NOT NULL,
    account_type            VARCHAR(30) NOT NULL,
    status                  VARCHAR(30) NOT NULL,
    last_synced_at          TIMESTAMP,
    linked_at               TIMESTAMP NOT NULL,
    unlinked_at             TIMESTAMP,
    UNIQUE (user_id, account_fingerprint)
);
