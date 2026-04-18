package br.com.edutech.modules.ai.repository;

import br.com.edutech.domain.Embedding;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;

// EmbeddingRepository.java
@Repository
public class EmbeddingRepository {

    private final JdbcClient jdbc;

    public EmbeddingRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public void save(Embedding embedding) {
        jdbc.sql("""
                INSERT INTO embeddings
                    (reference_id, reference_type, vector, content, created_at)
                VALUES
                    (:referenceId, :referenceType, :vector::vector, :content, :createdAt)
                """)
            .param("referenceId",   embedding.referenceId())
            .param("referenceType", embedding.referenceType())
            .param("vector",        vectorToString(embedding.vector()))
            .param("content",       embedding.content())
            .param("createdAt",     embedding.createdAt())
            .update();
    }

    public List<Embedding> findSimilar(float[] queryVector, int topK) {
        return jdbc.sql("""
                SELECT id, reference_id, reference_type, content, created_at
                FROM embeddings
                ORDER BY vector <=> :vector::vector
                LIMIT :topK
                """)
            .param("vector", vectorToString(queryVector))
            .param("topK",   topK)
            .query((rs, row) -> new Embedding(
                rs.getLong("id"),
                rs.getString("reference_id"),
                rs.getString("reference_type"),
                null,
                rs.getString("content"),
                rs.getTimestamp("created_at").toInstant()
            ))
            .list();
    }

    public void deleteByReference(String referenceId) {
        jdbc.sql("DELETE FROM embeddings WHERE reference_id = :referenceId")
            .param("referenceId", referenceId)
            .update();
    }

    private String vectorToString(float[] v) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < v.length; i++) {
            sb.append(v[i]);
            if (i < v.length - 1) sb.append(",");
        }
        return sb.append("]").toString();
    }
}