package br.com.edutech.modules.ai.service;

import br.com.edutech.domain.Embedding;
import br.com.edutech.modules.ai.repository.EmbeddingRepository;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.output.Response;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RagService {

    private final ChatModel           chatModel;
    private final EmbeddingModel      embeddingModel;
    private final EmbeddingRepository embeddingRepository;

    public RagService(ChatModel chatModel,
                      EmbeddingModel embeddingModel,
                      EmbeddingRepository embeddingRepository) {
        this.chatModel           = chatModel;
        this.embeddingModel      = embeddingModel;
        this.embeddingRepository = embeddingRepository;
    }

    public String query(String userQuestion) {
        Response<dev.langchain4j.data.embedding.Embedding> embResponse =
            embeddingModel.embed(userQuestion);
        float[] queryVector = embResponse.content().vector();

        List<Embedding> relevant = embeddingRepository.findSimilar(queryVector, 5);

        if (relevant.isEmpty()) {
            return chatModel.chat(userQuestion);
        }

        String context = relevant.stream()
            .map(Embedding::content)
            .collect(Collectors.joining("\n\n---\n\n"));

        String prompt = """
            Você é um tutor especializado em concursos públicos.
            Use apenas o contexto abaixo para responder.
            Se o contexto não contiver a resposta, diga que não encontrou informações.

            CONTEXTO:
            %s

            PERGUNTA: %s
            """.formatted(context, userQuestion);

        ChatResponse response = chatModel.chat(List.of(UserMessage.from(prompt)));
        return response.aiMessage().text();
    }

    public void ingest(String content, String referenceId, String referenceType) {
        List<String> chunks = splitIntoChunks(content, 500);
        for (String chunk : chunks) {
            Response<dev.langchain4j.data.embedding.Embedding> emb =
                embeddingModel.embed(chunk);
            embeddingRepository.save(new Embedding(
                null, referenceId, referenceType,
                emb.content().vector(), chunk, Instant.now()
            ));
        }
    }

    private List<String> splitIntoChunks(String text, int chunkSize) {
        List<String> chunks   = new ArrayList<>();
        String[]     words    = text.split("\\s+");
        StringBuilder current = new StringBuilder();
        for (String word : words) {
            current.append(word).append(" ");
            if (current.length() >= chunkSize) {
                chunks.add(current.toString().trim());
                current = new StringBuilder();
            }
        }
        if (!current.isEmpty()) chunks.add(current.toString().trim());
        return chunks;
    }
}