package br.com.edutech.modules.core.service;

import org.springframework.jdbc.core.simple.JdbcClient;   // ← import correto
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PomodoroService {

    private final JdbcClient jdbc;

    public PomodoroService(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Long start(String userId, String subject, int durationMin) {
        return jdbc.sql("""
                INSERT INTO pomodoro_session (user_id, subject, started_at, duration_min, completed)
                VALUES (:userId, :subject, NOW(), :duration, false)
                RETURNING id
                """)
            .param("userId",   userId)
            .param("subject",  subject)
            .param("duration", durationMin)
            .query(Long.class)
            .single();
    }

    public void finish(Long sessionId) {
        jdbc.sql("""
                UPDATE pomodoro_session
                SET ended_at = NOW(), completed = true
                WHERE id = :id
                """)
            .param("id", sessionId)
            .update();
    }

    public List<Map<String, Object>> history(String userId, int limit) {
        return jdbc.sql("""
                SELECT id, subject, started_at, ended_at, duration_min, completed
                FROM pomodoro_session
                WHERE user_id = :userId
                ORDER BY started_at DESC
                LIMIT :limit
                """)
            .param("userId", userId)
            .param("limit",  limit)
            .query((rs, row) -> {
                // HashMap<String, Object> evita o problema de inferência de tipo
                Map<String, Object> m = new HashMap<>();
                m.put("id",          rs.getLong("id"));
                m.put("subject",     rs.getString("subject") != null ? rs.getString("subject") : "");
                m.put("startedAt",   rs.getTimestamp("started_at").toInstant().toString());
                m.put("endedAt",     rs.getTimestamp("ended_at") != null
                                         ? rs.getTimestamp("ended_at").toInstant().toString() : "");
                m.put("durationMin", rs.getInt("duration_min"));
                m.put("completed",   rs.getBoolean("completed"));
                return m;
            })
            .list();
    }
}