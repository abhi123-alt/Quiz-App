package com.quizapp.controller;

import com.quizapp.dao.UserDAO;
import com.quizapp.model.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Shared authentication and authorization check for admin servlets and filters.
 */
final class AdminAuthHelper {
    private AdminAuthHelper() {
    }

    static User requireAdmin(HttpServletRequest request, HttpServletResponse response, UserDAO userDAO)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/admin/login");
            return null;
        }

        Object userIdObj = session.getAttribute("userId");
        if (!(userIdObj instanceof Integer)) {
            session.invalidate();
            response.sendRedirect(request.getContextPath() + "/admin/login");
            return null;
        }

        int userId = (Integer) userIdObj;
        User currentUser = userDAO.getUserById(userId);
        if (currentUser == null || !currentUser.isActive()) {
            session.invalidate();
            response.sendRedirect(request.getContextPath() + "/admin/login");
            return null;
        }

        if (!currentUser.isAnyAdmin()) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return null;
        }

        request.setAttribute("user", currentUser);
        return currentUser;
    }
}
