// SimuladoRepository.java
package br.com.edutech.modules.question.repository;

import br.com.edutech.domain.Simulado;
import br.com.edutech.domain.SimuladoResult;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.*;

@Repository
public class SimuladoRepository {

    private final JdbcClient jdbc;

    public SimuladoRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Long create(String userId, String title, String subject, List<Long> questionIds) {
        Long simuladoId = jdbc.sql("""
                INSERT INTO simulado (user_id, title, subject, status, created_at)
                VALUES (:userId, :title, :subject, 'PENDING', NOW())
                RETURNING id
                """)
            .param("userId",  userId)
            .param("title",   title)
            .param("subject", subject)
            .query(Long.class)
            .single();

        for (int i = 0; i < questionIds.size(); i++) {
            jdbc.sql("""
                    INSERT INTO simulado_question (simulado_id, question_id, position)
                    VALUES (:simuladoId, :questionId, :position)
                    """)
                .param("simuladoId",  simuladoId)
                .param("questionId",  questionIds.get(i))
                .param("position",    i)
                .update();
        }
        return simuladoId;
    }

    public Optional<Simulado> findById(Long id) {
        return jdbc.sql("""
                SELECT id, user_id, title, subject, status,
                       started_at, finished_at, created_at
                FROM simulado WHERE id = :id
                """)
            .param("id", id)
            .query((rs, row) -> new Simulado(
                rs.getLong("id"),
                rs.getString("user_id"),
                rs.getString("title"),
                rs.getString("subject"),
                rs.getString("status"),
                rs.getTimestamp("started_at")  != null ? rs.getTimestamp("started_at").toInstant()  : null,
                rs.getTimestamp("finished_at") != null ? rs.getTimestamp("finished_at").toInstant() : null,
                rs.getTimestamp("created_at").toInstant(),
                List.of()
            ))
            .optional();
    }

    public List<Simulado> findByUser(String userId) {
        return jdbc.sql("""
                SELECT id, user_id, title, subject, status,
                       started_at, finished_at, created_at
                FROM simulado WHERE user_id = :userId
                ORDER BY created_at DESC
                """)
            .param("userId", userId)
            .query((rs, row) -> new Simulado(
                rs.getLong("id"), rs.getString("user_id"),
                rs.getString("title"), rs.getString("subject"), rs.getString("status"),
                rs.getTimestamp("started_at")  != null ? rs.getTimestamp("started_at").toInstant()  : null,
                rs.getTimestamp("finished_at") != null ? rs.getTimestamp("finished_at").toInstant() : null,
                rs.getTimestamp("created_at").toInstant(), List.of()
            ))
            .list();
    }

    public void saveAnswer(Long simuladoId, Long questionId, String letter, boolean correct) {
        jdbc.sql("""
                UPDATE simulado_question
                SET answered_letter = :letter, correct = :correct
                WHERE simulado_id = :simuladoId AND question_id = :questionId
                """)
            .param("letter",     letter)
            .param("correct",    correct)
            .param("simuladoId", simuladoId)
            .param("questionId", questionId)
            .update();
    }

    public void finish(Long simuladoId, Instant finishedAt) {
        jdbc.sql("""
                UPDATE simulado
                SET status = 'FINISHED', finished_at = :finishedAt
                WHERE id = :id
                """)
            .param("finishedAt", finishedAt)
            .param("id",         simuladoId)
            .update();
    }

    public SimuladoResult buildResult(Long simuladoId) {
        var simulado = findById(simuladoId).orElseThrow();
        var details  = jdbc.sql("""
                SELECT sq.question_id, sq.answered_letter, sq.correct,
                       q.correct_alternative_id
                FROM simulado_question sq
                JOIN questions q ON q.id = sq.question_id
                WHERE sq.simulado_id = :simuladoId
                """)
            .param("simuladoId", simuladoId)
            .query((rs, row) -> new SimuladoResult.QuestionResult(
                rs.getLong("question_id"),
                rs.getString("answered_letter"),
                rs.getString("correct_alternative_id"),
                rs.getBoolean("correct")
            ))
            .list();

        int total   = details.size();
        int correct = (int) details.stream().filter(SimuladoResult.QuestionResult::correct).count();
        long duration = simulado.startedAt() != null && simulado.finishedAt() != null
            ? simulado.startedAt().until(simulado.finishedAt(), java.time.temporal.ChronoUnit.SECONDS)
            : 0L;

        return new SimuladoResult(simuladoId, simulado.userId(),
            total, correct, total > 0 ? (double) correct / total : 0.0,
            duration, details);
    }
}