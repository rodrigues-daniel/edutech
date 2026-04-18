// Embedding.java
package br.com.edutech.domain;

import java.time.Instant;

public record Embedding(
    Long id,
    String referenceId,
    String referenceType,
    float[] vector,
    String content,
    Instant createdAt
) {}