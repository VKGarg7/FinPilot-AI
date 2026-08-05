CREATE TABLE step_up_challenge (
    id                      UUID PRIMARY KEY,
    user_id                 UUID NOT NULL,
    action                  VARCHAR(40) NOT NULL,
    method                  VARCHAR(20) NOT NULL,
    status                  VARCHAR(20) NOT NULL,
    challenge_secret_hash   VARCHAR(255) NOT NULL,
    attempt_count           INT NOT NULL DEFAULT 0,
    created_at              TIMESTAMP NOT NULL,
    expires_at              TIMESTAMP NOT NULL,
    verified_at             TIMESTAMP,
    grace_expires_at        TIMESTAMP,
    consumed_at             TIMESTAMP
);

CREATE INDEX idx_step_up_challenge_user_id ON step_up_challenge (user_id);
