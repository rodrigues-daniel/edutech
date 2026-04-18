// Question.java
package br.com.edutech.domain;

import java.time.Instant;
import java.util.List;

public record Question(
    Long id,
    String content,
    String subject,
    String topic,
    String difficulty,
    String source,
    List<Alternative> alternatives,
    String correctAlternativeId,
    String explanation,
    Instant createdAt
) {}