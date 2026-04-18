// UserProgress.java
package br.com.edutech.domain;

import java.time.Instant;

public record UserProgress(
    Long id,
    String userId,
    String subject,
    int totalQuestions,
    int correctAnswers,
    double accuracy,
    Instant lastStudied
) {}