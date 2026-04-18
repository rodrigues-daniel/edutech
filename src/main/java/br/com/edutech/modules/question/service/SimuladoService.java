// SimuladoService.java
package br.com.edutech.modules.question.service;

import br.com.edutech.domain.Simulado;
import br.com.edutech.domain.SimuladoResult;
import br.com.edutech.modules.question.repository.SimuladoRepository;
import br.com.edutech.modules.question.repository.QuestionRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class SimuladoService {

    private final SimuladoRepository simuladoRepository;
    private final QuestionRepository questionRepository;

    public SimuladoService(SimuladoRepository simuladoRepository,
                           QuestionRepository questionRepository) {
        this.simuladoRepository = simuladoRepository;
        this.questionRepository = questionRepository;
    }

    public Simulado create(String userId, String title, String subject, int total) {
        List<Long> questionIds = questionRepository
            .findRandomIds(subject, total);
        Long id = simuladoRepository.create(userId, title, subject, questionIds);
        return simuladoRepository.findById(id).orElseThrow();
    }

    public Optional<Simulado> findById(Long id) {
        return simuladoRepository.findById(id);
    }

    public List<Simulado> findByUser(String userId) {
        return simuladoRepository.findByUser(userId);
    }

    public void answer(Long simuladoId, Long questionId, String letter) {
        var question = questionRepository.findById(questionId).orElseThrow();
        boolean correct = question.correctAlternativeId().equalsIgnoreCase(letter);
        simuladoRepository.saveAnswer(simuladoId, questionId, letter, correct);
    }

    public SimuladoResult finish(Long simuladoId) {
        simuladoRepository.finish(simuladoId, Instant.now());
        return simuladoRepository.buildResult(simuladoId);
    }
}