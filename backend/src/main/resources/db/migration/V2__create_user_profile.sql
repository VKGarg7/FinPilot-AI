CREATE TABLE user_profile (
    user_id                     UUID PRIMARY KEY,
    persona                     VARCHAR(30) NOT NULL,
    persona_source              VARCHAR(20) NOT NULL,
    persona_set_status          VARCHAR(20) NOT NULL,
    persona_confirmed_at        TIMESTAMP NOT NULL,
    next_reevaluation_due_at    TIMESTAMP NOT NULL
);
