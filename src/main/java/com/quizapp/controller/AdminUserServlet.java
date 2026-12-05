package com.quizapp.controller;

import com.quizapp.dao.UserDAO;
import com.quizapp.model.HistoryItem;
import com.quizapp.model.User;
import com.quizapp.model.UserPerformanceSummary;
import com.quizapp.service.AdminDashboardService;
import com.quizapp.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Admin servlet to list, search, inspect, and remove standard users.
 */
@WebServlet("/admin/users")
public class AdminUserServlet extends HttpServlet {
    private AdminDashboardService dashboardService;
    private UserDAO userDAO;
    private UserService userService;

    @Override
    public void init() throws ServletException {
        dashboardService = new AdminDashboardService();
        userDAO = new UserDAO();
        userService = new UserService();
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

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentAdmin = AdminAuthHelper.requireAdmin(request, response, userDAO);
        if (currentAdmin == null) {
            return;
        }
        if (!(currentAdmin.isSuperAdmin() || currentAdmin.isCanViewResults())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "You do not have permission to manage users.");
            return;
        }

        String action = request.getParameter("action");
        String search = request.getParameter("search");
        HttpSession session = request.getSession();

        boolean activate;
        if ("deactivate".equals(action) || "delete".equals(action)) {
            activate = false;
        } else if ("activate".equals(action) || "restore".equals(action)) {
            activate = true;
        } else {
            session.setAttribute("userError", "Unsupported user action.");
            response.sendRedirect(buildListRedirectUrl(request, search));
            return;
        }

        String userIdParam = request.getParameter("user_id");
        int targetUserId;
        try {
            targetUserId = Integer.parseInt(userIdParam != null ? userIdParam.trim() : "");
        } catch (NumberFormatException e) {
            session.setAttribute("userError", "Invalid user ID.");
            response.sendRedirect(buildListRedirectUrl(request, search));
            return;
        }

        if (targetUserId == currentAdmin.getUserId()) {
            session.setAttribute("userError", "You cannot deactivate your own account here.");
            response.sendRedirect(buildListRedirectUrl(request, search));
            return;
        }

        if (userService.setStandardUserActive(targetUserId, activate)) {
            session.setAttribute("userSuccess", activate
                    ? "User account restored (activated). They can now log in and take quizzes again."
                    : "User account marked deleted (deactivated). They cannot log in until restored.");
        } else {
            session.setAttribute("userError", "Could not update user status (account not found or protected admin role).");
        }
        response.sendRedirect(buildListRedirectUrl(request, search));
    }

    private String buildListRedirectUrl(HttpServletRequest request, String search) {
        String base = request.getContextPath() + "/admin/users";
        if (search == null || search.trim().isEmpty()) {
            return base;
        }
        return base + "?search=" + URLEncoder.encode(search.trim(), StandardCharsets.UTF_8);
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
