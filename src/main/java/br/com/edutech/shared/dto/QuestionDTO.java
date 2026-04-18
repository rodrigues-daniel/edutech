// shared/dto/QuestionDTO.java
package br.com.edutech.shared.dto;

import br.com.edutech.domain.Alternative;
import br.com.edutech.domain.Question;

import java.time.Instant;
import java.util.List;

public record QuestionDTO(
    String content,
    String subject,
    String topic,
    String difficulty,
    String source,
    List<AlternativeDTO> alternatives,
    String correctAlternativeId,
    String explanation
) {
    public Question toQuestion() {
        List<Alternative> alts = alternatives != null
            ? alternatives.stream()
                .map(a -> new Alternative(a.id(), a.letter(), a.content()))
                .toList()
            : List.of();

        return new Question(
            null,
            content,
            subject,
            topic,
            difficulty,
            source,
            alts,
            correctAlternativeId,
            explanation,
            Instant.now()
        );
    }

    public record AlternativeDTO(
        String id,
        String letter,
        String content
    ) {}
}