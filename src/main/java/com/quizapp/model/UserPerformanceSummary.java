package com.quizapp.model;

/**
 * Aggregated quiz performance summary for a single user, used on the Admin Users view.
 */
public class UserPerformanceSummary {
    private int userId;
    private String name;
    private String email;
    private String role;
    private int totalAttempts;
    private double bestPercentage;
    private double averagePercentage;
    private int maxScore;
    private boolean active = true;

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

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public int getTotalAttempts() {
        return totalAttempts;
    }

    public void setTotalAttempts(int totalAttempts) {
        this.totalAttempts = totalAttempts;
    }

    public double getBestPercentage() {
        return bestPercentage;
    }

    public void setBestPercentage(double bestPercentage) {
        this.bestPercentage = bestPercentage;
    }

    public double getAveragePercentage() {
        return averagePercentage;
    }

    public void setAveragePercentage(double averagePercentage) {
        this.averagePercentage = averagePercentage;
    }

    public int getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(int maxScore) {
        this.maxScore = maxScore;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
