-- V4__create_embeddings.sql
CREATE TABLE embeddings (
    id             BIGSERIAL    PRIMARY KEY,
    reference_id   VARCHAR(100) NOT NULL,
    reference_type VARCHAR(50)  NOT NULL,
    vector         vector(4096),
    content        TEXT,
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_embeddings_reference
    ON embeddings (reference_id, reference_type);

CREATE INDEX idx_embeddings_vector
    ON embeddings USING ivfflat (vector vector_cosine_ops)
    WITH (lists = 100);