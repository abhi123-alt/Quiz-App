package com.quizapp.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        performLogout(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        performLogout(request, response);
    }

    private void performLogout(HttpServletRequest request, HttpServletResponse response) throws IOException {
        boolean isAdmin = false;
        HttpSession session = request.getSession(false);
        if (session != null) {
            Object role = session.getAttribute("role");
            isAdmin = role != null
                    && ("Admin".equalsIgnoreCase(role.toString()) || "super_admin".equalsIgnoreCase(role.toString()));
            session.invalidate();
        }
        String target = isAdmin ? "/admin/login" : "/login";
        response.sendRedirect(request.getContextPath() + target);
    }
}
