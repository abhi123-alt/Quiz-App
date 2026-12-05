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

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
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
            request.setAttribute("error", "Too many failed login attempts. Please wait 1 minute and try again.");
            request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
            return;
        }

        if (password != null && password.length() > 72) {
            LoginRateLimiter.recordFailure(clientIp, email);
            request.setAttribute("error", "Invalid email or password.");
            request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
            return;
        }

        // Normal login only authenticates standard user accounts.
        User user = userService.login(email, password, "user");
        if (user != null) {
            LoginRateLimiter.recordSuccess(clientIp, email);
            HttpSession existingSession = request.getSession(false);
            if (existingSession != null) {
                existingSession.invalidate();
            }
            HttpSession session = request.getSession(true);
            request.changeSessionId();
            session.setAttribute("user", user);
            session.setAttribute("userId", user.getUserId());
            session.setAttribute("userName", user.getName());
            session.setAttribute("role", user.getRole());
            session.setAttribute("csrfToken", PasswordUtil.generateSecureToken());

            response.sendRedirect(request.getContextPath() + "/dashboard");
        } else {
            LoginRateLimiter.recordFailure(clientIp, email);
            request.setAttribute("error", "Invalid email or password.");
            request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
        }
    }
}
