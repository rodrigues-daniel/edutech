-- V6__create_user_progress.sql
CREATE TABLE user_progress (
    id              BIGSERIAL    PRIMARY KEY,
    user_id         VARCHAR(100) NOT NULL,
    subject         VARCHAR(100) NOT NULL,
    total_questions INT          NOT NULL DEFAULT 0,
    correct_answers INT          NOT NULL DEFAULT 0,
    last_studied    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    UNIQUE (user_id, subject)
);

CREATE INDEX idx_user_progress_user_id ON user_progress (user_id);