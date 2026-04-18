// QuestionService.java
package br.com.edutech.modules.question.service;

import br.com.edutech.domain.Question;
import br.com.edutech.modules.question.repository.QuestionRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class QuestionService {

    private final QuestionRepository questionRepository;

    public QuestionService(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    public List<Question> findAll(String subject, String difficulty, int limit, int offset) {
        if (subject != null && difficulty != null)
            return questionRepository.findBySubjectAndDifficulty(subject, difficulty);
        if (subject != null)
            return questionRepository.findBySubject(subject, limit, offset);
        return questionRepository.findAll(limit, offset);
    }

    public Optional<Question> findById(Long id) {
        return questionRepository.findById(id);
    }

    public Question save(Question question) {
        Long id = questionRepository.save(question);
        return questionRepository.findById(id).orElseThrow();
    }

    public Question update(Long id, Question question) {
        questionRepository.update(question);
        return questionRepository.findById(id).orElseThrow();
    }

    public void delete(Long id) {
        questionRepository.deleteById(id);
    }
}