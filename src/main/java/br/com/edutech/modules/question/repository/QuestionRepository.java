// modules/question/repository/QuestionRepository.java
package br.com.edutech.modules.question.repository;

import br.com.edutech.domain.Alternative;
import br.com.edutech.domain.Question;
import org.springframework.jdbc.core.simple.JdbcClient;  // ← import correto
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class QuestionRepository {

    private final JdbcClient jdbc;

    public QuestionRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<Question> findAll(int limit, int offset) {
        return jdbc.sql("""
                SELECT id, content, subject, topic, difficulty, source,
                       correct_alternative_id, explanation, created_at
                FROM questions
                ORDER BY created_at DESC
                LIMIT :limit OFFSET :offset
                """)
            .param("limit",  limit)
            .param("offset", offset)
            .query(this::mapQuestion)
            .list();
    }

    public Optional<Question> findById(Long id) {
        return jdbc.sql("""
                SELECT id, content, subject, topic, difficulty, source,
                       correct_alternative_id, explanation, created_at
                FROM questions WHERE id = :id
                """)
            .param("id", id)
            .query(this::mapQuestion)
            .optional();
    }

    public List<Question> findBySubject(String subject, int limit, int offset) {
        return jdbc.sql("""
                SELECT id, content, subject, topic, difficulty, source,
                       correct_alternative_id, explanation, created_at
                FROM questions
                WHERE subject = :subject
                ORDER BY created_at DESC
                LIMIT :limit OFFSET :offset
                """)
            .param("subject", subject)
            .param("limit",   limit)
            .param("offset",  offset)
            .query(this::mapQuestion)
            .list();
    }

    public List<Question> findBySubjectAndDifficulty(String subject, String difficulty) {
        return jdbc.sql("""
                SELECT id, content, subject, topic, difficulty, source,
                       correct_alternative_id, explanation, created_at
                FROM questions
                WHERE subject = :subject AND difficulty = :difficulty
                ORDER BY created_at DESC
                """)
            .param("subject",    subject)
            .param("difficulty", difficulty)
            .query(this::mapQuestion)
            .list();
    }

    public List<Long> findRandomIds(String subject, int total) {
        if (subject != null && !subject.isBlank()) {
            return jdbc.sql("""
                    SELECT id FROM questions
                    WHERE subject = :subject
                    ORDER BY RANDOM()
                    LIMIT :total
                    """)
                .param("subject", subject)
                .param("total",   total)
                .query(Long.class)
                .list();
        }
        return jdbc.sql("""
                SELECT id FROM questions
                ORDER BY RANDOM()
                LIMIT :total
                """)
            .param("total", total)
            .query(Long.class)
            .list();
    }

    public Long save(Question q) {
        return jdbc.sql("""
                INSERT INTO questions
                    (content, subject, topic, difficulty, source,
                     correct_alternative_id, explanation, created_at)
                VALUES
                    (:content, :subject, :topic, :difficulty, :source,
                     :correctAlternativeId, :explanation, :createdAt)
                RETURNING id
                """)
            .param("content",              q.content())
            .param("subject",              q.subject())
            .param("topic",                q.topic())
            .param("difficulty",           q.difficulty())
            .param("source",               q.source())
            .param("correctAlternativeId", q.correctAlternativeId())
            .param("explanation",          q.explanation())
            .param("createdAt",            q.createdAt())
            .query(Long.class)
            .single();
    }

    public void update(Question q) {
        jdbc.sql("""
                UPDATE questions
                SET content     = :content,
                    subject     = :subject,
                    topic       = :topic,
                    difficulty  = :difficulty,
                    explanation = :explanation
                WHERE id = :id
                """)
            .param("content",    q.content())
            .param("subject",    q.subject())
            .param("topic",      q.topic())
            .param("difficulty", q.difficulty())
            .param("explanation",q.explanation())
            .param("id",         q.id())
            .update();
    }

    public void deleteById(Long id) {
        jdbc.sql("DELETE FROM questions WHERE id = :id")
            .param("id", id)
            .update();
    }

    public int count() {
        return jdbc.sql("SELECT COUNT(*) FROM questions")
            .query(Integer.class)
            .single();
    }

    // Revisão espaçada — tabela criada na migration abaixo
    public List<Question> findDueForReview(String userId, String subject, Instant now) {
        return jdbc.sql("""
                SELECT q.id, q.content, q.subject, q.topic, q.difficulty,
                       q.source, q.correct_alternative_id, q.explanation, q.created_at
                FROM questions q
                JOIN question_review_schedule r
                    ON r.question_id = q.id AND r.user_id = :userId
                WHERE q.subject = :subject
                  AND r.next_review_at <= :now
                ORDER BY r.next_review_at ASC
                """)
            .param("userId",  userId)
            .param("subject", subject)
            .param("now",     now)
            .query(this::mapQuestion)
            .list();
    }

    public void upsertReviewSchedule(Long questionId, String userId,
                                     Instant nextReview, boolean correct) {
        jdbc.sql("""
                INSERT INTO question_review_schedule
                    (question_id, user_id, next_review_at, streak, last_correct, updated_at)
                VALUES
                    (:questionId, :userId, :nextReview, 1, :correct, NOW())
                ON CONFLICT (question_id, user_id) DO UPDATE
                    SET next_review_at = :nextReview,
                        streak         = CASE WHEN :correct
                                             THEN question_review_schedule.streak + 1
                                             ELSE 0 END,
                        last_correct   = :correct,
                        updated_at     = NOW()
                """)
            .param("questionId",  questionId)
            .param("userId",      userId)
            .param("nextReview",  nextReview)
            .param("correct",     correct)
            .update();
    }

    public int getReviewStreak(String userId, Long questionId) {
        return jdbc.sql("""
                SELECT COALESCE(streak, 0)
                FROM question_review_schedule
                WHERE user_id = :userId AND question_id = :questionId
                """)
            .param("userId",     userId)
            .param("questionId", questionId)
            .query(Integer.class)
            .optional()
            .orElse(0);
    }

    private Question mapQuestion(ResultSet rs, int row) throws SQLException {
        return new Question(
            rs.getLong("id"),
            rs.getString("content"),
            rs.getString("subject"),
            rs.getString("topic"),
            rs.getString("difficulty"),
            rs.getString("source"),
            List.of(),
            rs.getString("correct_alternative_id"),
            rs.getString("explanation"),
            rs.getTimestamp("created_at").toInstant()
        );
    }
}