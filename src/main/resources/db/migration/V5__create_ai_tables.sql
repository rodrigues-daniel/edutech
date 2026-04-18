-- V5__create_ai_tables.sql
CREATE TABLE ai_history (
    id         BIGSERIAL    PRIMARY KEY,
    session_id VARCHAR(100) NOT NULL,
    role       VARCHAR(20)  NOT NULL CHECK (role IN ('user', 'assistant', 'system')),
    content    TEXT         NOT NULL,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_ai_history_session ON ai_history (session_id, created_at ASC);

CREATE TABLE ai_context (
    id          BIGSERIAL    PRIMARY KEY,
    context_key VARCHAR(200) NOT NULL UNIQUE,
    content     TEXT,
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);