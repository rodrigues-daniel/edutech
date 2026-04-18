// domain/TheoryContent.java
package br.com.edutech.domain;

import java.time.Instant;
import java.util.List;

public record TheoryContent(
    Long id,
    String subject,
    String topic,
    String title,
    String body,
    List<String> tags,
    Instant createdAt,
    Instant updatedAt
) {}