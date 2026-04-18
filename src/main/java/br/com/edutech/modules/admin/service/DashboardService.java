// DashboardService.java
package br.com.edutech.modules.admin.service;


import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class DashboardService {

    private final JdbcClient jdbc;

    public DashboardService(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Map<String, Object> getSummary() {
        int totalQuestions = jdbc.sql("SELECT COUNT(*) FROM questions")
            .query(Integer.class).single();
        int totalEmbeddings = jdbc.sql("SELECT COUNT(*) FROM embeddings")
            .query(Integer.class).single();
        int totalSessions = jdbc.sql("SELECT COUNT(DISTINCT session_id) FROM ai_history")
            .query(Integer.class).single();
        int totalSimulados = jdbc.sql("SELECT COUNT(*) FROM simulado")
            .query(Integer.class).single();
        int totalPalaces = jdbc.sql("SELECT COUNT(*) FROM memory_palace")
            .query(Integer.class).single();

        return Map.of(
            "totalQuestions",  totalQuestions,
            "totalEmbeddings", totalEmbeddings,
            "totalAiSessions", totalSessions,
            "totalSimulados",  totalSimulados,
            "totalPalaces",    totalPalaces
        );
    }
}