// UserProgressRepository.java
package br.com.edutech.modules.question.repository;

import br.com.edutech.domain.UserProgress;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class UserProgressRepository {

    private final JdbcClient jdbc;

    public UserProgressRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<UserProgress> findByUser(String userId) {
        return jdbc.sql("""
                SELECT id, user_id, subject, total_questions, correct_answers, last_studied
                FROM user_progress WHERE user_id = :userId
                ORDER BY subject
                """)
            .param("userId", userId)
            .query(this::map)
            .list();
    }

    public void upsert(UserProgress p) {
        jdbc.sql("""
                INSERT INTO user_progress (user_id, subject, total_questions, correct_answers, last_studied)
                VALUES (:userId, :subject, :total, :correct, :lastStudied)
                ON CONFLICT (user_id, subject) DO UPDATE
                    SET total_questions = user_progress.total_questions + :total,
                        correct_answers = user_progress.correct_answers + :correct,
                        last_studied    = :lastStudied
                """)
            .param("userId",      p.userId())
            .param("subject",     p.subject())
            .param("total",       p.totalQuestions())
            .param("correct",     p.correctAnswers())
            .param("lastStudied", p.lastStudied())
            .update();
    }

    private UserProgress map(ResultSet rs, int row) throws SQLException {
        int total   = rs.getInt("total_questions");
        int correct = rs.getInt("correct_answers");
        return new UserProgress(
            rs.getLong("id"),
            rs.getString("user_id"),
            rs.getString("subject"),
            total, correct,
            total > 0 ? (double) correct / total : 0.0,
            rs.getTimestamp("last_studied").toInstant()
        );
    }
}