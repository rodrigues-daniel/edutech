-- V7__create_theory.sql
CREATE TABLE theory_content (
    id         BIGSERIAL    PRIMARY KEY,
    subject    VARCHAR(100) NOT NULL,
    topic      VARCHAR(200) NOT NULL,
    title      VARCHAR(300) NOT NULL,
    body       TEXT         NOT NULL,
    tags       TEXT[],
    created_at TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_theory_subject ON theory_content (subject);
CREATE INDEX idx_theory_topic   ON theory_content (topic);