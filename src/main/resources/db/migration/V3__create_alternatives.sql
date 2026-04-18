-- V3__create_alternatives.sql
CREATE TABLE alternatives (
    id          VARCHAR(50)  PRIMARY KEY,
    question_id BIGINT       NOT NULL
                    REFERENCES questions (id) ON DELETE CASCADE,
    letter      CHAR(1)      NOT NULL,
    content     TEXT         NOT NULL
);

CREATE INDEX idx_alternatives_question_id ON alternatives (question_id);