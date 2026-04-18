// EmbeddingService.java
package br.com.edutech.modules.ai.service;

import br.com.edutech.domain.Embedding;
import br.com.edutech.modules.ai.repository.EmbeddingRepository;
import dev.langchain4j.model.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class EmbeddingService {

    private final EmbeddingModel embeddingModel;
    private final EmbeddingRepository embeddingRepository;

    public EmbeddingService(EmbeddingModel embeddingModel,
                            EmbeddingRepository embeddingRepository) {
        this.embeddingModel      = embeddingModel;
        this.embeddingRepository = embeddingRepository;
    }

    public float[] embed(String text) {
        return embeddingModel.embed(text).content().vector();
    }

    public void embedAndSave(String content, String referenceId, String referenceType) {
        float[] vector = embed(content);
        embeddingRepository.save(new Embedding(
            null, referenceId, referenceType, vector, content, Instant.now()
        ));
    }

    public List<Embedding> findSimilar(String query, int topK) {
        float[] vector = embed(query);
        return embeddingRepository.findSimilar(vector, topK);
    }
}