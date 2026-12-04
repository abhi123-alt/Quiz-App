package com.quizapp.controller;

import com.quizapp.dao.UserDAO;
import com.quizapp.model.Quiz;
import com.quizapp.model.QuizAttemptDetail;
import com.quizapp.model.QuizMaxResult;
import com.quizapp.service.AdminDashboardService;
import com.quizapp.service.QuizService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * Admin servlet to display quiz-wise maximum results and top-scoring users for every quiz.
 */
@WebServlet("/admin/quiz-results")
public class AdminQuizResultsServlet extends HttpServlet {
    private AdminDashboardService dashboardService;
    private QuizService quizService;
    private UserDAO userDAO;

    @Override
    public void init() throws ServletException {
        dashboardService = new AdminDashboardService();
        quizService = new QuizService();
        userDAO = new UserDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (AdminAuthHelper.requireAdmin(request, response, userDAO) == null) {
            return;
        }

        String quizIdParam = request.getParameter("quiz_id");
        if (quizIdParam != null && !quizIdParam.trim().isEmpty()) {
            showQuizAttempts(request, response, quizIdParam);
            return;
        }

        showQuizMaxResults(request, response);
    }

    private void showQuizMaxResults(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String search = request.getParameter("search");
        String trimmedSearch = search != null ? search.trim() : "";

        List<QuizMaxResult> quizResults = dashboardService.getQuizWiseMaxResults(trimmedSearch);

        int attemptedQuizzes = 0;
        int totalAttemptsCount = 0;
        double highestPercentage = 0.0;
        for (QuizMaxResult qr : quizResults) {
            totalAttemptsCount += qr.getTotalAttempts();
            if (qr.getTotalAttempts() > 0) {
                attemptedQuizzes++;
                if (qr.getMaxPercentage() > highestPercentage) {
                    highestPercentage = qr.getMaxPercentage();
                }
            }
        }

        request.setAttribute("quizResults", quizResults);
        request.setAttribute("search", trimmedSearch);
        request.setAttribute("attemptedQuizzes", attemptedQuizzes);
        request.setAttribute("totalAttemptsCount", totalAttemptsCount);
        request.setAttribute("highestPercentage", highestPercentage);
        request.getRequestDispatcher("/WEB-INF/views/admin/quiz-results.jsp").forward(request, response);
    }

    private void showQuizAttempts(HttpServletRequest request, HttpServletResponse response, String quizIdParam)
            throws ServletException, IOException {
        int quizId;
        try {
            quizId = Integer.parseInt(quizIdParam.trim());
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid quiz_id");
            return;
        }

        Quiz quiz = quizService.getQuizById(quizId);
        if (quiz == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Quiz not found");
            return;
        }

        List<QuizAttemptDetail> attempts = dashboardService.getAttemptsByQuizId(quizId);

        request.setAttribute("quiz", quiz);
        request.setAttribute("attempts", attempts);
        request.getRequestDispatcher("/WEB-INF/views/admin/quiz-attempts.jsp").forward(request, response);
    }
}
