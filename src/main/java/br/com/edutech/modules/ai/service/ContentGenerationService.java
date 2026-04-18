package br.com.edutech.modules.ai.service;

import dev.langchain4j.model.chat.ChatModel;
import org.springframework.stereotype.Service;

@Service
public class ContentGenerationService {

    private final ChatModel chatModel;

    public ContentGenerationService(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    public String generateFlashcard(String topic) {
        return chatModel.chat("""
            Crie um flashcard para o tema: %s
            Formato:
            FRENTE: [pergunta concisa]
            VERSO: [resposta objetiva, máx 3 linhas]
            """.formatted(topic));
    }

    public String generateMnemonic(String content) {
        return chatModel.chat("""
            Crie um mnemônico criativo para memorizar:
            %s
            Use acrônimos ou associações visuais em português.
            """.formatted(content));
    }

    public String generateQuestion(String subject, String topic, String difficulty) {
        return chatModel.chat("""
            Crie uma questão objetiva estilo concurso público.
            Disciplina: %s | Tema: %s | Dificuldade: %s
            Responda SOMENTE com JSON válido:
            {
              "content": "enunciado",
              "alternatives": [
                {"letter": "A", "content": "..."},
                {"letter": "B", "content": "..."},
                {"letter": "C", "content": "..."},
                {"letter": "D", "content": "..."},
                {"letter": "E", "content": "..."}
              ],
              "correctLetter": "X",
              "explanation": "..."
            }
            """.formatted(subject, topic, difficulty));
    }

    public String generateSummary(String content) {
        return chatModel.chat("""
            Resuma em bullets objetivos para estudo:
            %s
            Máximo 10 tópicos. Priorize o que cai em concursos.
            """.formatted(content));
    }
}