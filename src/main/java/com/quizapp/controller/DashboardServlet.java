package com.quizapp.controller;

import com.quizapp.model.HistoryItem;
import com.quizapp.model.Quiz;
import com.quizapp.model.User;
import com.quizapp.service.AttemptService;
import com.quizapp.service.QuizService;
import com.quizapp.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {
    private AttemptService attemptService;
    private QuizService quizService;
    private UserService userService;

    @Override
    public void init() throws ServletException {
        attemptService = new AttemptService();
        quizService = new QuizService();
        userService = new UserService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, private");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        int userId = (Integer) session.getAttribute("userId");

        // Reuse verified User from session when available to minimize Neon DB round-trips.
        User user = (User) session.getAttribute("user");
        if (user == null || user.getUserId() != userId) {
            user = userService.getUserById(userId);
        }
        if (user == null) {
            session.invalidate();
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        if (user.isAnyAdmin()) {
            response.sendRedirect(request.getContextPath() + "/admin/dashboard");
            return;
        }

        // Single query for user history; derive dashboard stats in memory instead of 3 extra queries.
        List<HistoryItem> history = attemptService.getUserHistory(userId);
        int totalAttempts = history.size();
        double bestScore = 0.0;
        double sumScore = 0.0;
        for (HistoryItem item : history) {
            double pct = item.getPercentage();
            if (pct > bestScore) {
                bestScore = pct;
            }
            sumScore += pct;
        }
        double averageScore = totalAttempts > 0 ? Math.round((sumScore / totalAttempts) * 100.0) / 100.0 : 0.0;

        // Cached quiz list (0 DB queries on cache hit).
        List<Quiz> quizzes = quizService.getAllQuizzes();
        List<HistoryItem> recentHistory = history.size() > 5 ? history.subList(0, 5) : history;

        request.setAttribute("totalAttempts", totalAttempts);
        request.setAttribute("bestScore", bestScore);
        request.setAttribute("averageScore", averageScore);
        request.setAttribute("recentHistory", recentHistory);
        request.setAttribute("quizzes", quizzes);
        request.setAttribute("user", user);

        request.getRequestDispatcher("/WEB-INF/views/user/dashboard.jsp").forward(request, response);
    }
}
