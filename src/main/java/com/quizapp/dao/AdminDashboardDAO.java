package com.quizapp.dao;

import com.quizapp.model.HistoryItem;
import com.quizapp.model.QuizAttemptDetail;
import com.quizapp.model.QuizMaxResult;
import com.quizapp.model.UserPerformanceSummary;
import com.quizapp.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class AdminDashboardDAO {

    public int[] getDashboardCounts() {
        String sql = """
                SELECT (SELECT COUNT(*) FROM quizzes),
                       (SELECT COUNT(*) FROM questions),
                       (SELECT COUNT(*) FROM quiz_attempt),
                       (SELECT COUNT(*) FROM users)
                """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return new int[]{rs.getInt(1), rs.getInt(2), rs.getInt(3), rs.getInt(4)};
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new int[]{0, 0, 0, 0};
    }

    public int getTotalQuizzes() {
        String sql = "SELECT COUNT(*) FROM quizzes";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int getTotalQuestions() {
        String sql = "SELECT COUNT(*) FROM questions";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    public int getTotalAttempts() {
        String sql = "SELECT COUNT(*) FROM quiz_attempt";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    public int getTotalUsers() {
        String sql = "SELECT COUNT(*) FROM users";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    /**
     * Returns all non-admin users along with their quiz performance summary, optionally filtered by email or name.
     */
    public List<UserPerformanceSummary> getAllUsersPerformance(String searchQuery) {
        List<UserPerformanceSummary> users = new ArrayList<>();
        boolean hasFilter = searchQuery != null && !searchQuery.trim().isEmpty();
        String sql = """
                SELECT u.user_id,
                       u.name,
                       u.email,
                       u.role,
                       u.is_active,
                       COUNT(qa.attempt_id) AS total_attempts,
                       COALESCE(MAX(CASE WHEN qa.total_questions > 0 THEN (qa.score * 100.0 / qa.total_questions) ELSE 0 END), 0) AS best_percentage,
                       COALESCE(ROUND(AVG(CASE WHEN qa.total_questions > 0 THEN (qa.score * 100.0 / qa.total_questions) ELSE 0 END), 2), 0) AS avg_percentage,
                       COALESCE(MAX(qa.score), 0) AS max_score
                FROM users u
                LEFT JOIN quiz_attempt qa ON u.user_id = qa.user_id
                WHERE COALESCE(LOWER(TRIM(u.role)), '') NOT IN ('admin', 'super_admin')
                """
                + (hasFilter ? " AND (LOWER(u.email) LIKE ? OR LOWER(u.name) LIKE ?) " : "")
                + """
                GROUP BY u.user_id, u.name, u.email, u.role, u.is_active
                ORDER BY u.user_id ASC
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            if (hasFilter) {
                String pattern = "%" + searchQuery.trim().toLowerCase() + "%";
                ps.setString(1, pattern);
                ps.setString(2, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    users.add(mapUserPerformanceSummary(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    /**
     * Returns performance summary for a single non-admin user by ID.
     */
    public UserPerformanceSummary getUserPerformanceSummaryById(int userId) {
        String sql = """
                SELECT u.user_id,
                       u.name,
                       u.email,
                       u.role,
                       u.is_active,
                       COUNT(qa.attempt_id) AS total_attempts,
                       COALESCE(MAX(CASE WHEN qa.total_questions > 0 THEN (qa.score * 100.0 / qa.total_questions) ELSE 0 END), 0) AS best_percentage,
                       COALESCE(ROUND(AVG(CASE WHEN qa.total_questions > 0 THEN (qa.score * 100.0 / qa.total_questions) ELSE 0 END), 2), 0) AS avg_percentage,
                       COALESCE(MAX(qa.score), 0) AS max_score
                FROM users u
                LEFT JOIN quiz_attempt qa ON u.user_id = qa.user_id
                WHERE u.user_id = ?
                  AND COALESCE(LOWER(TRIM(u.role)), '') NOT IN ('admin', 'super_admin')
                GROUP BY u.user_id, u.name, u.email, u.role, u.is_active
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUserPerformanceSummary(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Returns all quiz attempts made by a specific user, newest first.
     */
    public List<HistoryItem> getUserAttemptHistory(int userId) {
        List<HistoryItem> history = new ArrayList<>();
        String sql = """
                SELECT qa.attempt_id,
                       qa.quiz_id,
                       qa.score,
                       qa.total_questions,
                       qa.started_at,
                       qa.completed_at,
                       q.title,
                       q.category,
                       q.difficulty
                FROM quiz_attempt qa
                INNER JOIN quizzes q ON qa.quiz_id = q.quiz_id
                WHERE qa.user_id = ?
                ORDER BY qa.started_at DESC
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    HistoryItem item = new HistoryItem();
                    item.setAttempt_id(rs.getInt("attempt_id"));
                    item.setQuiz_id(rs.getInt("quiz_id"));
                    item.setTitle(rs.getString("title"));
                    item.setCategory(rs.getString("category"));
                    item.setDifficulty(rs.getString("difficulty"));
                    item.setScore(rs.getInt("score"));
                    item.setTotal_questions(rs.getInt("total_questions"));
                    item.setStarted_at(rs.getTimestamp("started_at"));
                    item.setCompleted_at(rs.getTimestamp("completed_at"));
                    history.add(item);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return history;
    }

    /**
     * Returns quiz-wise maximum results and top-scoring user(s) for every quiz.
     */
    public List<QuizMaxResult> getQuizWiseMaxResults(String searchQuery) {
        Map<Integer, QuizMaxResult> resultMap = new LinkedHashMap<>();
        boolean hasFilter = searchQuery != null && !searchQuery.trim().isEmpty();

        String quizSql = """
                SELECT q.quiz_id,
                       q.title,
                       q.description,
                       q.category,
                       q.difficulty,
                       q.time_limit,
                       COUNT(qa.attempt_id) AS total_attempts,
                       COALESCE(MAX(qa.score), 0) AS max_score,
                       COALESCE(MAX(CASE WHEN qa.total_questions > 0 THEN (qa.score * 100.0 / qa.total_questions) ELSE 0 END), 0) AS max_percentage,
                       COALESCE(ROUND(AVG(CASE WHEN qa.total_questions > 0 THEN (qa.score * 100.0 / qa.total_questions) ELSE 0 END), 2), 0) AS avg_percentage
                FROM quizzes q
                LEFT JOIN quiz_attempt qa ON q.quiz_id = qa.quiz_id
                """
                + (hasFilter ? " WHERE LOWER(q.title) LIKE ? OR LOWER(q.category) LIKE ? " : "")
                + """
                GROUP BY q.quiz_id, q.title, q.description, q.category, q.difficulty, q.time_limit, q.created_at
                ORDER BY q.created_at DESC
                """;

        String topScorerSql = """
                SELECT qa.quiz_id,
                       qa.user_id,
                       u.name,
                       u.email,
                       qa.score,
                       qa.total_questions,
                       qa.started_at
                FROM quiz_attempt qa
                INNER JOIN users u ON qa.user_id = u.user_id
                INNER JOIN (
                    SELECT quiz_id, MAX(score) AS max_score
                    FROM quiz_attempt
                    GROUP BY quiz_id
                ) m ON qa.quiz_id = m.quiz_id AND qa.score = m.max_score
                ORDER BY qa.quiz_id ASC,
                         CASE WHEN qa.total_questions > 0 THEN (qa.score * 100.0 / qa.total_questions) ELSE 0 END DESC,
                         qa.started_at DESC
                """;

        try (Connection connection = DBConnection.getConnection()) {
            try (PreparedStatement ps = connection.prepareStatement(quizSql)) {
                if (hasFilter) {
                    String pattern = "%" + searchQuery.trim().toLowerCase() + "%";
                    ps.setString(1, pattern);
                    ps.setString(2, pattern);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        QuizMaxResult item = new QuizMaxResult();
                        item.setQuizId(rs.getInt("quiz_id"));
                        item.setTitle(rs.getString("title"));
                        item.setDescription(rs.getString("description"));
                        item.setCategory(rs.getString("category"));
                        item.setDifficulty(rs.getString("difficulty"));
                        item.setTimeLimit(rs.getInt("time_limit"));
                        item.setTotalAttempts(rs.getInt("total_attempts"));
                        item.setMaxScore(rs.getInt("max_score"));
                        item.setMaxPercentage(rs.getDouble("max_percentage"));
                        item.setAveragePercentage(rs.getDouble("avg_percentage"));
                        resultMap.put(item.getQuizId(), item);
                    }
                }
            }

            if (!resultMap.isEmpty()) {
                Map<Integer, Set<Integer>> seenUsersByQuiz = new HashMap<>();
                try (PreparedStatement ps = connection.prepareStatement(topScorerSql);
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int quizId = rs.getInt("quiz_id");
                        QuizMaxResult quizResult = resultMap.get(quizId);
                        if (quizResult == null) {
                            continue;
                        }
                        int userId = rs.getInt("user_id");
                        // Deduplicate if the same user achieved the max score across multiple attempts.
                        Set<Integer> seenUsers = seenUsersByQuiz.computeIfAbsent(quizId, k -> new HashSet<>());
                        if (!seenUsers.add(userId)) {
                            continue;
                        }

                        int score = rs.getInt("score");
                        int totalQuestions = rs.getInt("total_questions");

                        QuizMaxResult.TopScorer scorer = new QuizMaxResult.TopScorer();
                        scorer.setUserId(userId);
                        scorer.setName(rs.getString("name"));
                        scorer.setEmail(rs.getString("email"));
                        scorer.setScore(score);
                        scorer.setTotalQuestions(totalQuestions);
                        scorer.setPercentage(totalQuestions > 0 ? (score * 100.0) / totalQuestions : 0.0);
                        scorer.setStartedAt(rs.getTimestamp("started_at"));
                        quizResult.getTopScorers().add(scorer);

                        if (quizResult.getMaxTotalQuestions() == 0) {
                            quizResult.setMaxTotalQuestions(totalQuestions);
                        }
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return new ArrayList<>(resultMap.values());
    }

    /**
     * Returns all user attempts for a given quiz, ordered from highest score to lowest.
     */
    public List<QuizAttemptDetail> getAttemptsByQuizId(int quizId) {
        List<QuizAttemptDetail> attempts = new ArrayList<>();
        String sql = """
                SELECT qa.attempt_id,
                       qa.user_id,
                       u.name AS user_name,
                       u.email AS user_email,
                       qa.quiz_id,
                       q.title AS quiz_title,
                       qa.score,
                       qa.total_questions,
                       qa.started_at,
                       qa.completed_at
                FROM quiz_attempt qa
                INNER JOIN users u ON qa.user_id = u.user_id
                INNER JOIN quizzes q ON qa.quiz_id = q.quiz_id
                WHERE qa.quiz_id = ?
                ORDER BY qa.score DESC,
                         CASE WHEN qa.total_questions > 0 THEN (qa.score * 100.0 / qa.total_questions) ELSE 0 END DESC,
                         qa.started_at DESC
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, quizId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    QuizAttemptDetail detail = new QuizAttemptDetail();
                    detail.setAttemptId(rs.getInt("attempt_id"));
                    detail.setUserId(rs.getInt("user_id"));
                    detail.setUserName(rs.getString("user_name"));
                    detail.setUserEmail(rs.getString("user_email"));
                    detail.setQuizId(rs.getInt("quiz_id"));
                    detail.setQuizTitle(rs.getString("quiz_title"));
                    detail.setScore(rs.getInt("score"));
                    detail.setTotalQuestions(rs.getInt("total_questions"));
                    detail.setStartedAt(rs.getTimestamp("started_at"));
                    detail.setCompletedAt(rs.getTimestamp("completed_at"));
                    attempts.add(detail);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return attempts;
    }

    private UserPerformanceSummary mapUserPerformanceSummary(ResultSet rs) throws SQLException {
        UserPerformanceSummary summary = new UserPerformanceSummary();
        summary.setUserId(rs.getInt("user_id"));
        summary.setName(rs.getString("name"));
        summary.setEmail(rs.getString("email"));
        summary.setRole(rs.getString("role"));
        summary.setActive(rs.getBoolean("is_active"));
        summary.setTotalAttempts(rs.getInt("total_attempts"));
        summary.setBestPercentage(rs.getDouble("best_percentage"));
        summary.setAveragePercentage(rs.getDouble("avg_percentage"));
        summary.setMaxScore(rs.getInt("max_score"));
        return summary;
    }
}
