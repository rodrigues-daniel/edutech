-- V8__create_pomodoro.sql
CREATE TABLE pomodoro_session (
    id           BIGSERIAL   PRIMARY KEY,
    user_id      VARCHAR(100) NOT NULL,
    subject      VARCHAR(100),
    started_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    ended_at     TIMESTAMPTZ,
    duration_min INT          NOT NULL DEFAULT 25,
    completed    BOOLEAN      NOT NULL DEFAULT FALSE
);

CREATE INDEX idx_pomodoro_user ON pomodoro_session (user_id, started_at DESC);