-- V11__create_review_schedule.sql
CREATE TABLE question_review_schedule (
    id             BIGSERIAL    PRIMARY KEY,
    question_id    BIGINT       NOT NULL REFERENCES questions (id) ON DELETE CASCADE,
    user_id        VARCHAR(100) NOT NULL,
    next_review_at TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    streak         INT          NOT NULL DEFAULT 0,
    last_correct   BOOLEAN,
    updated_at     TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    UNIQUE (question_id, user_id)
);

CREATE INDEX idx_review_schedule_user
    ON question_review_schedule (user_id, next_review_at ASC);