package br.com.edutech.modules.ai.repository;

import br.com.edutech.domain.ChatMessage;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class AiHistoryRepository {

    private final JdbcClient jdbc;

    public AiHistoryRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<ChatMessage> findBySession(String sessionId) {
        return jdbc.sql("""
                SELECT id, session_id, role, content, created_at
                FROM ai_history
                WHERE session_id = :sessionId
                ORDER BY created_at ASC
                """)
            .param("sessionId", sessionId)
            .query((rs, row) -> new ChatMessage(
                rs.getLong("id"),
                rs.getString("session_id"),
                rs.getString("role"),
                rs.getString("content"),
                rs.getTimestamp("created_at").toInstant()
            ))
            .list();
    }

    public void save(ChatMessage message) {
        jdbc.sql("""
                INSERT INTO ai_history (session_id, role, content, created_at)
                VALUES (:sessionId, :role, :content, :createdAt)
                """)
            .param("sessionId", message.sessionId())
            .param("role",      message.role())
            .param("content",   message.content())
            .param("createdAt", message.createdAt())
            .update();
    }

    public void deleteSession(String sessionId) {
        jdbc.sql("DELETE FROM ai_history WHERE session_id = :sessionId")
            .param("sessionId", sessionId)
            .update();
    }

    public List<String> listSessions() {
        return jdbc.sql("""
                SELECT DISTINCT session_id FROM ai_history ORDER BY session_id
                """)
            .query(String.class)
            .list();
    }
}