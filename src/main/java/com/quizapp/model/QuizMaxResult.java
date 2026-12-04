package com.quizapp.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Quiz-wise maximum result summary, including the highest-scoring user(s) for that quiz.
 */
public class QuizMaxResult {
    private int quizId;
    private String title;
    private String description;
    private String category;
    private String difficulty;
    private int timeLimit;
    private int totalAttempts;
    private int maxScore;
    private int maxTotalQuestions;
    private double maxPercentage;
    private double averagePercentage;
    private List<TopScorer> topScorers = new ArrayList<>();

    public static class TopScorer {
        private int userId;
        private String name;
        private String email;
        private int score;
        private int totalQuestions;
        private double percentage;
        private Timestamp startedAt;

        public int getUserId() {
            return userId;
        }

        public void setUserId(int userId) {
            this.userId = userId;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public int getScore() {
            return score;
        }

        public void setScore(int score) {
            this.score = score;
        }

        public int getTotalQuestions() {
            return totalQuestions;
        }

        public void setTotalQuestions(int totalQuestions) {
            this.totalQuestions = totalQuestions;
        }

        public double getPercentage() {
            return percentage;
        }

        public void setPercentage(double percentage) {
            this.percentage = percentage;
        }

        public Timestamp getStartedAt() {
            return startedAt;
        }

        public void setStartedAt(Timestamp startedAt) {
            this.startedAt = startedAt;
        }
    }

    public int getQuizId() {
        return quizId;
    }

    public void setQuizId(int quizId) {
        this.quizId = quizId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public int getTimeLimit() {
        return timeLimit;
    }

    public void setTimeLimit(int timeLimit) {
        this.timeLimit = timeLimit;
    }

    public int getTotalAttempts() {
        return totalAttempts;
    }

    public void setTotalAttempts(int totalAttempts) {
        this.totalAttempts = totalAttempts;
    }

    public int getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(int maxScore) {
        this.maxScore = maxScore;
    }

    public int getMaxTotalQuestions() {
        return maxTotalQuestions;
    }

    public void setMaxTotalQuestions(int maxTotalQuestions) {
        this.maxTotalQuestions = maxTotalQuestions;
    }

    public double getMaxPercentage() {
        return maxPercentage;
    }

    public void setMaxPercentage(double maxPercentage) {
        this.maxPercentage = maxPercentage;
    }

    public double getAveragePercentage() {
        return averagePercentage;
    }

    public void setAveragePercentage(double averagePercentage) {
        this.averagePercentage = averagePercentage;
    }

    public List<TopScorer> getTopScorers() {
        return topScorers;
    }

    public void setTopScorers(List<TopScorer> topScorers) {
        this.topScorers = topScorers;
    }
}
