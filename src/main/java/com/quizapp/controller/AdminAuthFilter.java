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
 * Central security filter protecting all /admin/* routes, enforcing admin hierarchy,
 * granular permissions, no-store cache headers, and CSRF validation on POST requests.
 */
@WebFilter("/admin/*")
public class AdminAuthFilter implements Filter {

    private final UserDAO userDAO = new UserDAO();

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, private");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        String path = request.getRequestURI().substring(request.getContextPath().length());
        if ("/admin/login".equals(path)) {
            chain.doFilter(request, response);
            return;
        }

        User currentUser = AdminAuthHelper.requireAdmin(request, response, userDAO);
        if (currentUser == null) {
            return;
        }

        HttpSession session = request.getSession(false);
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

        // Enforce hierarchical permissions on sensitive routes.
        if ("/admin/admins".equals(path) && !currentUser.isSuperAdmin()) {
            denyAccess(request, response, "super_admin");
            return;
        }
        if (("/admin/quizzes".equals(path) || "/admin/questions".equals(path))
                && !(currentUser.isSuperAdmin() || currentUser.isCanManageQuizzes())) {
            denyAccess(request, response, "quizzes");
            return;
        }
        if (("/admin/users".equals(path) || "/admin/quiz-results".equals(path))
                && !(currentUser.isSuperAdmin() || currentUser.isCanViewResults())) {
            denyAccess(request, response, "results");
            return;
        }

        chain.doFilter(request, response);
    }

    private void denyAccess(HttpServletRequest request, HttpServletResponse response, String reason) throws IOException {
        if ("POST".equalsIgnoreCase(request.getMethod())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "You do not have permission for this action.");
            return;
        }
        response.sendRedirect(request.getContextPath() + "/admin/dashboard?denied=" + reason);
    }
}
