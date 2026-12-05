package com.quizapp.controller;

import com.quizapp.dao.UserDAO;
import com.quizapp.model.User;
import com.quizapp.util.PasswordUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Enforces authentication, active account verification, no-store cache headers,
 * and CSRF validation on protected student/user routes.
 */
@WebFilter(urlPatterns = {"/dashboard", "/quizzes", "/create-attempt", "/history", "/profile"})
public class UserAuthFilter implements Filter {

    private static final long SESSION_VERIFY_TTL_MS = 15_000L;
    private final UserDAO userDAO = new UserDAO();

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, private");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute("userId") instanceof Integer)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        int userId = (Integer) session.getAttribute("userId");
        User currentUser = (User) session.getAttribute("user");
        Object verifiedAtObj = session.getAttribute("userVerifiedAtMs");
        long now = System.currentTimeMillis();
        boolean isPost = "POST".equalsIgnoreCase(request.getMethod());
        boolean cacheValid = currentUser != null
                && currentUser.getUserId() == userId
                && verifiedAtObj instanceof Long
                && (now - (Long) verifiedAtObj) < SESSION_VERIFY_TTL_MS;

        if (isPost || !cacheValid) {
            currentUser = userDAO.getUserById(userId);
            if (currentUser == null || !currentUser.isActive()) {
                session.invalidate();
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }
            session.setAttribute("user", currentUser);
            session.setAttribute("userName", currentUser.getName());
            session.setAttribute("userVerifiedAtMs", now);
        } else if (!currentUser.isActive()) {
            session.invalidate();
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        if (currentUser.isAnyAdmin()) {
            response.sendRedirect(request.getContextPath() + "/admin/dashboard");
            return;
        }

        String csrfToken = (String) session.getAttribute("csrfToken");
        if (csrfToken == null || csrfToken.isBlank()) {
            csrfToken = PasswordUtil.generateSecureToken();
            session.setAttribute("csrfToken", csrfToken);
        }

        if ("POST".equalsIgnoreCase(request.getMethod())) {
            String submittedToken = request.getParameter("csrfToken");
            boolean validCsrf = submittedToken != null
                    && MessageDigest.isEqual(
                    csrfToken.getBytes(StandardCharsets.UTF_8),
                    submittedToken.getBytes(StandardCharsets.UTF_8)
            );
            if (!validCsrf) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid or missing CSRF token.");
                return;
            }
        }

        chain.doFilter(request, response);
    }
}
