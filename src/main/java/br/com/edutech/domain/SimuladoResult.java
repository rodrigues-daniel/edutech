// SimuladoResult.java
package br.com.edutech.domain;

import java.util.List;

public record SimuladoResult(
    Long simuladoId,
    String userId,
    int totalQuestions,
    int correctAnswers,
    double accuracy,
    long durationSeconds,
    List<QuestionResult> details
) {
    public record QuestionResult(
        Long questionId,
        String answeredLetter,
        String correctLetter,
        boolean correct
    ) {}
}