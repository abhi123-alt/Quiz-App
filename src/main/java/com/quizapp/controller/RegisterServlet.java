package com.quizapp.controller;

import com.quizapp.model.User;
import com.quizapp.service.UserService;
import com.quizapp.util.RequestRateLimiter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String honeypot = request.getParameter("website");
        if (honeypot != null && !honeypot.isBlank()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid request.");
            return;
        }

        String clientIp = RequestRateLimiter.extractClientIp(request);
        if (!RequestRateLimiter.allowRegistration(clientIp)) {
            request.setAttribute("error", "Too many registration attempts. Please try again later.");
            request.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(request, response);
            return;
        }

        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        if (name == null || name.trim().isEmpty()
                || email == null || email.trim().isEmpty()) {
            request.setAttribute("error", "Name and email are required.");
            request.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(request, response);
            return;
        }

        if (name.trim().length() > 100 || email.trim().length() > 150) {
            request.setAttribute("error", "Name or email exceeds allowed length.");
            request.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(request, response);
            return;
        }

        if (password == null || password.length() < 6 || password.length() > 72) {
            request.setAttribute("error", "Password must be between 6 and 72 characters.");
            request.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(request, response);
            return;
        }

        if (!password.equals(confirmPassword)) {
            request.setAttribute("error", "Passwords do not match.");
            request.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(request, response);
            return;
        }

        User user = new User();
        user.setName(name.trim());
        user.setEmail(email.trim().toLowerCase());
        user.setPassword(password);
        // Public registration always creates a standard user account.
        user.setRole("user");

        final UserService userService = new UserService();
        boolean isRegistered = userService.register(user);
        if (isRegistered) {
            HttpSession session = request.getSession();
            session.setAttribute("success", "Registration Successful! Please login.");
            response.sendRedirect(request.getContextPath() + "/login");
        } else {
            request.setAttribute("error", "Email already exists or registration failed.");
            request.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(request, response);
        }
    }
}
