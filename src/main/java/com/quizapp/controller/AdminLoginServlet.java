package com.quizapp.controller;

import com.quizapp.model.User;
import com.quizapp.service.UserService;
import com.quizapp.util.LoginRateLimiter;
import com.quizapp.util.PasswordUtil;
import com.quizapp.util.RequestRateLimiter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/admin/login")
public class AdminLoginServlet extends HttpServlet {

    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("userId") != null) {
            String role = (String) session.getAttribute("role");
            if (role != null && ("Admin".equalsIgnoreCase(role.trim()) || "super_admin".equalsIgnoreCase(role.trim()))) {
                response.sendRedirect(request.getContextPath() + "/admin/dashboard");
                return;
            }
        }
        request.getRequestDispatcher("/WEB-INF/views/auth/admin-login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String honeypot = request.getParameter("website");
        if (honeypot != null && !honeypot.isBlank()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid request.");
            return;
        }

        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String clientIp = RequestRateLimiter.extractClientIp(request);

        if (LoginRateLimiter.isBlocked(clientIp, email)) {
            request.setAttribute("attemptedEmail", email != null ? email.trim() : "");
            request.setAttribute("error", "Too many failed login attempts. Please wait 1 minute and try again.");
            request.getRequestDispatcher("/WEB-INF/views/auth/admin-login.jsp").forward(request, response);
            return;
        }

        if (password != null && password.length() > 72) {
            LoginRateLimiter.recordFailure(clientIp, email);
            request.setAttribute("attemptedEmail", email != null ? email.trim() : "");
            request.setAttribute("error", "Invalid admin email/password, or account access has been revoked.");
            request.getRequestDispatcher("/WEB-INF/views/auth/admin-login.jsp").forward(request, response);
            return;
        }

        User admin = userService.loginAdmin(email, password);
        if (admin != null) {
            LoginRateLimiter.recordSuccess(clientIp, email);
            HttpSession existingSession = request.getSession(false);
            if (existingSession != null) {
                existingSession.invalidate();
            }
            HttpSession session = request.getSession(true);
            request.changeSessionId();
            session.setAttribute("user", admin);
            session.setAttribute("userId", admin.getUserId());
            session.setAttribute("userName", admin.getName());
            session.setAttribute("role", admin.getRole());
            session.setAttribute("csrfToken", PasswordUtil.generateSecureToken());

            response.sendRedirect(request.getContextPath() + "/admin/dashboard");
        } else {
            LoginRateLimiter.recordFailure(clientIp, email);
            request.setAttribute("attemptedEmail", email != null ? email.trim() : "");
            request.setAttribute("error", "Invalid admin email/password, or account access has been revoked.");
            request.getRequestDispatcher("/WEB-INF/views/auth/admin-login.jsp").forward(request, response);
        }
    }
}
