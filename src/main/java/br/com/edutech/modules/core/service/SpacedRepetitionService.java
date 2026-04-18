// SpacedRepetitionService.java
package br.com.edutech.modules.core.service;


import br.com.edutech.domain.Question;
import br.com.edutech.modules.question.repository.QuestionRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

@Service
public class SpacedRepetitionService {

    // Intervalos SM-2 simplificado (dias)
    private static final int[] INTERVALS = {1, 3, 7, 14, 30};

    private final QuestionRepository questionRepository;

    public SpacedRepetitionService(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    public List<Question> getDueForReview(String userId, String subject) {
        return questionRepository.findDueForReview(userId, subject, Instant.now());
    }

    public Map<String, Object> scheduleNext(Long questionId, String userId, boolean correct) {
        int nextInterval = correct ? nextInterval(userId, questionId) : 1;
        Instant nextReview = Instant.now().plus(nextInterval, ChronoUnit.DAYS);
        questionRepository.upsertReviewSchedule(questionId, userId, nextReview, correct);
        return Map.of("questionId", questionId, "nextReviewAt", nextReview, "intervalDays", nextInterval);
    }

    private int nextInterval(String userId, Long questionId) {
        int streak = questionRepository.getReviewStreak(userId, questionId);
        int idx = Math.min(streak, INTERVALS.length - 1);
        return INTERVALS[idx];
    }
}