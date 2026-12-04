package com.quizapp.controller;

import com.quizapp.dao.UserDAO;
import com.quizapp.model.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Shared authentication and authorization check for admin servlets.
 */
final class AdminAuthHelper {
    private AdminAuthHelper() {
    }

    static User requireAdmin(HttpServletRequest request, HttpServletResponse response, UserDAO userDAO)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return null;
        }

        int userId = (Integer) session.getAttribute("userId");
        User currentUser = userDAO.getUserById(userId);
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return null;
        }

        if (!"Admin".equalsIgnoreCase(currentUser.getRole())) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return null;
        }

        request.setAttribute("user", currentUser);
        return currentUser;
    }
}
