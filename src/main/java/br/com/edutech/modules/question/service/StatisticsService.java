// StatisticsService.java
package br.com.edutech.modules.question.service;

import br.com.edutech.domain.UserProgress;
import br.com.edutech.modules.question.repository.UserProgressRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StatisticsService {

    private final UserProgressRepository progressRepository;

    public StatisticsService(UserProgressRepository progressRepository) {
        this.progressRepository = progressRepository;
    }

    public List<UserProgress> getProgress(String userId) {
        return progressRepository.findByUser(userId);
    }

    public Map<String, Double> getAccuracyBySubject(String userId) {
        return progressRepository.findByUser(userId).stream()
            .collect(Collectors.toMap(
                UserProgress::subject,
                UserProgress::accuracy
            ));
    }

    public Map<String, Object> getSummary(String userId) {
        List<UserProgress> progress = progressRepository.findByUser(userId);
        int total   = progress.stream().mapToInt(UserProgress::totalQuestions).sum();
        int correct = progress.stream().mapToInt(UserProgress::correctAnswers).sum();
        return Map.of(
            "totalQuestions", total,
            "correctAnswers", correct,
            "overallAccuracy", total > 0 ? (double) correct / total : 0.0,
            "subjectCount", progress.size()
        );
    }
}