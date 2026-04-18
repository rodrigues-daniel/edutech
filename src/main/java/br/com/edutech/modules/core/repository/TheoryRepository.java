// TheoryRepository.java
package br.com.edutech.modules.core.repository;

import br.com.edutech.domain.TheoryContent;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Repository
public class TheoryRepository {

    private final JdbcClient jdbc;

    public TheoryRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<TheoryContent> findAll(int limit, int offset) {
        return jdbc.sql("""
                SELECT id, subject, topic, title, body, tags, created_at, updated_at
                FROM theory_content
                ORDER BY created_at DESC
                LIMIT :limit OFFSET :offset
                """)
            .param("limit",  limit)
            .param("offset", offset)
            .query(this::map)
            .list();
    }

    public List<TheoryContent> findBySubject(String subject, int limit, int offset) {
        return jdbc.sql("""
                SELECT id, subject, topic, title, body, tags, created_at, updated_at
                FROM theory_content
                WHERE subject = :subject
                ORDER BY created_at DESC
                LIMIT :limit OFFSET :offset
                """)
            .param("subject", subject)
            .param("limit",   limit)
            .param("offset",  offset)
            .query(this::map)
            .list();
    }

    public Optional<TheoryContent> findById(Long id) {
        return jdbc.sql("""
                SELECT id, subject, topic, title, body, tags, created_at, updated_at
                FROM theory_content WHERE id = :id
                """)
            .param("id", id)
            .query(this::map)
            .optional();
    }

    public Long save(TheoryContent t) {
        return jdbc.sql("""
                INSERT INTO theory_content (subject, topic, title, body, tags, created_at, updated_at)
                VALUES (:subject, :topic, :title, :body, :tags, NOW(), NOW())
                RETURNING id
                """)
            .param("subject", t.subject())
            .param("topic",   t.topic())
            .param("title",   t.title())
            .param("body",    t.body())
            .param("tags",    t.tags() != null ? t.tags().toArray(String[]::new) : null)
            .query(Long.class)
            .single();
    }

    public void update(Long id, TheoryContent t) {
        jdbc.sql("""
                UPDATE theory_content
                SET subject = :subject, topic = :topic, title = :title,
                    body = :body, tags = :tags, updated_at = NOW()
                WHERE id = :id
                """)
            .param("subject", t.subject())
            .param("topic",   t.topic())
            .param("title",   t.title())
            .param("body",    t.body())
            .param("tags",    t.tags() != null ? t.tags().toArray(String[]::new) : null)
            .param("id",      id)
            .update();
    }

    public void delete(Long id) {
        jdbc.sql("DELETE FROM theory_content WHERE id = :id")
            .param("id", id)
            .update();
    }

    private TheoryContent map(ResultSet rs, int row) throws SQLException {
        var arr = (java.sql.Array) rs.getObject("tags");
        List<String> tags = arr != null
            ? List.of((String[]) arr.getArray())
            : List.of();
        return new TheoryContent(
            rs.getLong("id"),
            rs.getString("subject"),
            rs.getString("topic"),
            rs.getString("title"),
            rs.getString("body"),
            tags,
            rs.getTimestamp("created_at").toInstant(),
            rs.getTimestamp("updated_at").toInstant()
        );
    }
}