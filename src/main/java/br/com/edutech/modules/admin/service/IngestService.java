package br.com.edutech.modules.admin.service;

import br.com.edutech.domain.Question;
import br.com.edutech.modules.ai.service.RagService;
import br.com.edutech.modules.question.service.QuestionService;
import br.com.edutech.shared.dto.IngestResult;
import br.com.edutech.shared.dto.QuestionDTO;
import br.com.edutech.shared.validation.QuestionValidator;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class IngestService {

    private final QuestionService   questionService;
    private final RagService        ragService;
    private final QuestionValidator validator;
    private final ObjectMapper      objectMapper;

    public IngestService(QuestionService questionService,
                         RagService ragService,
                         QuestionValidator validator,
                         ObjectMapper objectMapper) {
        this.questionService = questionService;
        this.ragService      = ragService;
        this.validator       = validator;
        this.objectMapper    = objectMapper;
    }

    public IngestResult ingestJson(String jsonContent) {
        List<QuestionDTO> dtos;
        try {
            dtos = objectMapper.readValue(
                jsonContent,
                new TypeReference<List<QuestionDTO>>() {}
            );
        } catch (Exception e) {
            return new IngestResult(0, 1, List.of("JSON inválido: " + e.getMessage()));
        }

        int saved  = 0;
        int errors = 0;
        List<String> messages = new ArrayList<>();

        for (QuestionDTO dto : dtos) {
            try {
                // 1. converte DTO → domain
                Question question = dto.toQuestion();

                // 2. valida o domain (não o DTO)
                validator.validate(question);

                // 3. salva — retorna Question (não Long)
                Question saved_ = questionService.save(question);

                // 4. indexa no pgvector usando o id do domain salvo
                String textToEmbed = saved_.content()
                    + (saved_.explanation() != null ? " " + saved_.explanation() : "");
                ragService.ingest(textToEmbed, String.valueOf(saved_.id()), "QUESTION");

                saved++;
            } catch (Exception e) {
                errors++;
                messages.add("Erro: " + e.getMessage());
            }
        }

        return new IngestResult(saved, errors, messages);
    }
}