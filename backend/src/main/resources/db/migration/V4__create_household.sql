CREATE TABLE household (
    id                   UUID PRIMARY KEY,
    name                 VARCHAR(120) NOT NULL,
    created_by_user_id   UUID NOT NULL,
    created_at           TIMESTAMP NOT NULL
);

CREATE TABLE household_member (
    id             UUID PRIMARY KEY,
    household_id   UUID NOT NULL REFERENCES household (id),
    user_id        UUID NOT NULL,
    status         VARCHAR(20) NOT NULL,
    joined_at      TIMESTAMP NOT NULL,
    left_at        TIMESTAMP
);

CREATE INDEX idx_household_member_household_id ON household_member (household_id);
CREATE INDEX idx_household_member_user_id ON household_member (user_id);

CREATE TABLE household_invite (
    id                    UUID PRIMARY KEY,
    household_id          UUID NOT NULL REFERENCES household (id),
    invited_by_user_id    UUID NOT NULL,
    invited_user_id       UUID,
    invited_contact       VARCHAR(255) NOT NULL,
    status                VARCHAR(20) NOT NULL,
    created_at            TIMESTAMP NOT NULL,
    expires_at            TIMESTAMP NOT NULL,
    resolved_at           TIMESTAMP,
    reminder_sent_at      TIMESTAMP
);

CREATE INDEX idx_household_invite_household_id ON household_invite (household_id);
CREATE INDEX idx_household_invite_contact_status ON household_invite (invited_contact, status);

CREATE TABLE household_sharing_consent (
    id                      UUID PRIMARY KEY,
    household_member_id     UUID NOT NULL REFERENCES household_member (id),
    category                VARCHAR(30) NOT NULL,
    granted                 BOOLEAN NOT NULL,
    updated_at              TIMESTAMP NOT NULL,
    CONSTRAINT uq_sharing_consent_member_category UNIQUE (household_member_id, category)
);

CREATE TABLE household_dependent (
    id                  UUID PRIMARY KEY,
    household_id        UUID NOT NULL REFERENCES household (id),
    guardian_user_id     UUID NOT NULL,
    name                VARCHAR(120) NOT NULL,
    education_stage     VARCHAR(30) NOT NULL,
    created_at          TIMESTAMP NOT NULL
);

CREATE INDEX idx_household_dependent_household_id ON household_dependent (household_id);
