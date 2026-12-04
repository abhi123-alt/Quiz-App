package com.quizapp.controller;

import com.quizapp.dao.UserDAO;
import com.quizapp.model.HistoryItem;
import com.quizapp.model.UserPerformanceSummary;
import com.quizapp.service.AdminDashboardService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * Admin servlet to list all users (searchable by Gmail/name) and view each user's quiz performance.
 */
@WebServlet("/admin/users")
public class AdminUserServlet extends HttpServlet {
    private AdminDashboardService dashboardService;
    private UserDAO userDAO;

    @Override
    public void init() throws ServletException {
        dashboardService = new AdminDashboardService();
        userDAO = new UserDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (AdminAuthHelper.requireAdmin(request, response, userDAO) == null) {
            return;
        }

        String action = request.getParameter("action");
        String userIdParam = request.getParameter("user_id");

        if ("performance".equals(action) || (userIdParam != null && !userIdParam.trim().isEmpty())) {
            showUserPerformance(request, response, userIdParam);
            return;
        }

        listUsers(request, response);
    }

    private void listUsers(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String search = request.getParameter("search");
        if (search == null) {
            search = request.getParameter("email");
        }
        String trimmedSearch = search != null ? search.trim() : "";

        List<UserPerformanceSummary> users = dashboardService.getAllUsersPerformance(trimmedSearch);
        int totalAttemptsCount = 0;
        int activeUsersCount = 0;
        for (UserPerformanceSummary u : users) {
            totalAttemptsCount += u.getTotalAttempts();
            if (u.getTotalAttempts() > 0) {
                activeUsersCount++;
            }
        }

        request.setAttribute("users", users);
        request.setAttribute("search", trimmedSearch);
        request.setAttribute("totalAttemptsCount", totalAttemptsCount);
        request.setAttribute("activeUsersCount", activeUsersCount);
        request.getRequestDispatcher("/WEB-INF/views/admin/users.jsp").forward(request, response);
    }

    private void showUserPerformance(HttpServletRequest request, HttpServletResponse response, String userIdParam)
            throws ServletException, IOException {
        if (userIdParam == null || userIdParam.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/admin/users");
            return;
        }

        int targetUserId;
        try {
            targetUserId = Integer.parseInt(userIdParam.trim());
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid user_id");
            return;
        }

        UserPerformanceSummary targetUser = dashboardService.getUserPerformanceSummaryById(targetUserId);
        if (targetUser == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "User not found");
            return;
        }

        List<HistoryItem> history = dashboardService.getUserAttemptHistory(targetUserId);

        request.setAttribute("targetUser", targetUser);
        request.setAttribute("history", history);
        request.getRequestDispatcher("/WEB-INF/views/admin/user-performance.jsp").forward(request, response);
    }
}
