package com.quizapp.service;

import com.quizapp.dao.AdminDashboardDAO;
import com.quizapp.model.HistoryItem;
import com.quizapp.model.QuizAttemptDetail;
import com.quizapp.model.QuizMaxResult;
import com.quizapp.model.UserPerformanceSummary;

import java.util.List;

public class AdminDashboardService {
    private final AdminDashboardDAO dashboardDAO;

    public AdminDashboardService() {
        dashboardDAO = new AdminDashboardDAO();
    }

    public int[] getDashboardCounts() {
        return dashboardDAO.getDashboardCounts();
    }

    public int getTotalQuizzes() {
        return dashboardDAO.getTotalQuizzes();
    }

    public int getTotalQuestions() {
        return dashboardDAO.getTotalQuestions();
    }

    public int getTotalAttempts() {
        return dashboardDAO.getTotalAttempts();
    }

    public int getTotalUsers() {
        return dashboardDAO.getTotalUsers();
    }

    public List<UserPerformanceSummary> getAllUsersPerformance(String searchQuery) {
        return dashboardDAO.getAllUsersPerformance(searchQuery);
    }

    public UserPerformanceSummary getUserPerformanceSummaryById(int userId) {
        return dashboardDAO.getUserPerformanceSummaryById(userId);
    }

    public List<HistoryItem> getUserAttemptHistory(int userId) {
        return dashboardDAO.getUserAttemptHistory(userId);
    }

    public List<QuizMaxResult> getQuizWiseMaxResults(String searchQuery) {
        return dashboardDAO.getQuizWiseMaxResults(searchQuery);
    }

    public List<QuizAttemptDetail> getAttemptsByQuizId(int quizId) {
        return dashboardDAO.getAttemptsByQuizId(quizId);
    }
}