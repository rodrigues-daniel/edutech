-- V2__create_questions.sql
CREATE TABLE questions (
    id                     BIGSERIAL    PRIMARY KEY,
    content                TEXT         NOT NULL,
    subject                VARCHAR(100) NOT NULL,
    topic                  VARCHAR(200),
    difficulty             VARCHAR(10)  NOT NULL
                               CHECK (difficulty IN ('EASY', 'MEDIUM', 'HARD')),
    source                 VARCHAR(200),
    correct_alternative_id VARCHAR(50),
    explanation            TEXT,
    created_at             TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_questions_subject    ON questions (subject);
CREATE INDEX idx_questions_difficulty ON questions (difficulty);
CREATE INDEX idx_questions_created_at ON questions (created_at DESC);