// Simulado.java
package br.com.edutech.domain;

import java.time.Instant;
import java.util.List;

public record Simulado(
    Long id,
    String userId,
    String title,
    String subject,
    String status,
    Instant startedAt,
    Instant finishedAt,
    Instant createdAt,
    List<SimuladoQuestion> questions
) {
    public record SimuladoQuestion(
        Long id,
        Long questionId,
        String answeredLetter,
        Boolean correct,
        int position
    ) {}
}