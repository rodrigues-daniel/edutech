// QuestionValidator.java
package br.com.edutech.shared.validation;

import br.com.edutech.domain.Question;
import org.springframework.stereotype.Component;

@Component
public class QuestionValidator {

    public void validate(Question q) {
        if (q.content() == null || q.content().isBlank())
            throw new IllegalArgumentException("Enunciado da questão não pode ser vazio.");
        if (q.subject() == null || q.subject().isBlank())
            throw new IllegalArgumentException("Disciplina não pode ser vazia.");
        if (q.alternatives() == null || q.alternatives().size() < 2)
            throw new IllegalArgumentException("A questão deve ter ao menos 2 alternativas.");
        if (q.correctAlternativeId() == null || q.correctAlternativeId().isBlank())
            throw new IllegalArgumentException("Alternativa correta não informada.");
        boolean validCorrect = q.alternatives().stream()
            .anyMatch(a -> a.id().equalsIgnoreCase(q.correctAlternativeId()));
        if (!validCorrect)
            throw new IllegalArgumentException(
                "Alternativa correta '%s' não encontrada nas alternativas.".formatted(q.correctAlternativeId()));
    }
}