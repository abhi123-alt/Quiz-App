package com.quizapp.dao;

import com.quizapp.model.Option;
import com.quizapp.util.DBConnection;
import com.quizapp.util.QuizContentCache;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class OptionDAO {

    public OptionDAO() throws SQLException {
        // Connections are acquired per operation to avoid stale serverless connections.
    }

    // ADD OPTION
    public boolean addOption(Option option) {
        String sql = """
                INSERT INTO options
                (question_id, option_text, is_correct)
                VALUES (?, ?, ?)
                """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, option.getQuestion_id());
            ps.setString(2, option.getOption_text());
            ps.setBoolean(3, option.isIs_correct());
            boolean inserted = ps.executeUpdate() > 0;
            if (inserted) {
                QuizContentCache.invalidateAll();
            }
            return inserted;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // GET ALL OPTIONS FOR A QUIZ IN A SINGLE QUERY (grouped by question_id)
    public Map<Integer, List<Option>> getOptionsGroupedByQuizId(int quiz_id) {
        Map<Integer, List<Option>> grouped = new HashMap<>();
        String sql = """
                SELECT o.option_id,
                       o.question_id,
                       o.option_text,
                       o.is_correct
                FROM options o
                INNER JOIN questions q ON o.question_id = q.question_id
                WHERE q.quiz_id = ?
                ORDER BY o.question_id ASC, o.option_id ASC
                """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, quiz_id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Option option = mapOption(rs);
                    grouped.computeIfAbsent(option.getQuestion_id(), k -> new ArrayList<>()).add(option);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return grouped;
    }

    // GET ALL OPTIONS FOR A QUIZ INDEXED BY option_id (for O(1) grading)
    public Map<Integer, Option> getOptionsMapByQuizId(int quiz_id) {
        Map<Integer, Option> byId = new LinkedHashMap<>();
        String sql = """
                SELECT o.option_id,
                       o.question_id,
                       o.option_text,
                       o.is_correct
                FROM options o
                INNER JOIN questions q ON o.question_id = q.question_id
                WHERE q.quiz_id = ?
                """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, quiz_id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Option option = mapOption(rs);
                    byId.put(option.getOption_id(), option);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return byId;
    }

    // GET OPTIONS BY QUESTION ID
    public List<Option> getOptionsByQuestionId(int question_id) {
        List<Option> options = new ArrayList<>();
        String sql = """
                SELECT option_id,
                       question_id,
                       option_text,
                       is_correct
                FROM options
                WHERE question_id = ?
                ORDER BY option_id
                """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, question_id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    options.add(mapOption(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return options;
    }

    // GET OPTION BY ID
    public Option getOptionById(int option_id) {
        String sql = """
                SELECT option_id,
                       question_id,
                       option_text,
                       is_correct
                FROM options
                WHERE option_id = ?
                """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, option_id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapOption(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // DELETE OPTIONS OF A QUESTION
    public boolean deleteOptionsByQuestionId(int question_id) {
        String deleteAnswersSql = """
                DELETE FROM attempt_answers
                WHERE question_id = ?
                   OR selected_option_id IN (SELECT option_id FROM options WHERE question_id = ?)
                """;
        String deleteOptionsSql = """
                DELETE FROM options
                WHERE question_id = ?
                """;
        try (Connection connection = DBConnection.getConnection()) {
            try (PreparedStatement psAnswers = connection.prepareStatement(deleteAnswersSql)) {
                psAnswers.setInt(1, question_id);
                psAnswers.setInt(2, question_id);
                psAnswers.executeUpdate();
            }
            try (PreparedStatement ps = connection.prepareStatement(deleteOptionsSql)) {
                ps.setInt(1, question_id);
                ps.executeUpdate();
                QuizContentCache.invalidateAll();
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private Option mapOption(ResultSet rs) throws SQLException {
        Option option = new Option();
        option.setOption_id(rs.getInt("option_id"));
        option.setQuestion_id(rs.getInt("question_id"));
        option.setOption_text(rs.getString("option_text"));
        option.setIs_correct(rs.getBoolean("is_correct"));
        return option;
    }
}
