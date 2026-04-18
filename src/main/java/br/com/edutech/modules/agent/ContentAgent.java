// ContentAgent.java
package br.com.edutech.modules.agent;

import br.com.edutech.modules.ai.service.ContentGenerationService;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Component;

@Component
public class ContentAgent {

    private final ContentGenerationService contentService;

    public ContentAgent(ContentGenerationService contentService) {
        this.contentService = contentService;
    }

    @Tool("Gera uma questão objetiva no estilo concurso público")
    public String generateQuestion(String subject, String topic, String difficulty) {
        return contentService.generateQuestion(subject, topic, difficulty);
    }

    @Tool("Gera um resumo em bullets de um conteúdo fornecido")
    public String generateSummary(String content) {
        return contentService.generateSummary(content);
    }

    @Tool("Gera um mnemônico criativo para memorização")
    public String generateMnemonic(String content) {
        return contentService.generateMnemonic(content);
    }

    @Tool("Gera flashcard (frente e verso) para um tema")
    public String generateFlashcard(String topic) {
        return contentService.generateFlashcard(topic);
    }

    public String generateFromInput(String input) {
        return contentService.generateSummary(input);
    }
}