// TheoryService.java
package br.com.edutech.modules.core.service;

import br.com.edutech.domain.TheoryContent;
import br.com.edutech.modules.core.repository.TheoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TheoryService {

    private final TheoryRepository theoryRepository;

    public TheoryService(TheoryRepository theoryRepository) {
        this.theoryRepository = theoryRepository;
    }

    public List<TheoryContent> findAll(String subject, int limit, int offset) {
        if (subject != null && !subject.isBlank())
            return theoryRepository.findBySubject(subject, limit, offset);
        return theoryRepository.findAll(limit, offset);
    }

    public Optional<TheoryContent> findById(Long id) {
        return theoryRepository.findById(id);
    }

    public TheoryContent save(TheoryContent content) {
        Long id = theoryRepository.save(content);
        return theoryRepository.findById(id).orElseThrow();
    }

    public TheoryContent update(Long id, TheoryContent content) {
        theoryRepository.update(id, content);
        return theoryRepository.findById(id).orElseThrow();
    }

    public void delete(Long id) {
        theoryRepository.delete(id);
    }
}