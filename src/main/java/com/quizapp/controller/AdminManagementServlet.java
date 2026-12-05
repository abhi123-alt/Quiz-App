package com.quizapp.controller;

import com.quizapp.model.User;
import com.quizapp.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * Super Admin controller for creating Semi-Admins,
 * assigning credentials, and granting or revoking permissions.
 */
@WebServlet("/admin/admins")
public class AdminManagementServlet extends HttpServlet {

    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        renderPage(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        User currentSuperAdmin = (User) request.getAttribute("user");

        if ("create".equals(action)) {
            handleCreate(request, currentSuperAdmin);
        } else if ("update_permissions".equals(action)) {
            handleUpdatePermissions(request);
        } else if ("reset_password".equals(action)) {
            handleResetPassword(request);
        } else if ("demote".equals(action)) {
            handleDemote(request);
        } else {
            request.setAttribute("error", "Unknown admin management action.");
        }

        renderPage(request, response);
    }

    private void handleCreate(HttpServletRequest request, User currentSuperAdmin) {
        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String department = request.getParameter("department");
        boolean canManageQuizzes = request.getParameter("canManageQuizzes") != null;
        boolean canViewResults = request.getParameter("canViewResults") != null;

        if (name == null || name.trim().isEmpty() || email == null || email.trim().isEmpty()) {
            request.setAttribute("error", "Name and email are required.");
            return;
        }
        if (password == null || password.length() < 6 || password.length() > 72) {
            request.setAttribute("error", "Password must be between 6 and 72 characters.");
            return;
        }

        boolean created = userService.createSemiAdmin(
                name,
                email,
                password,
                department,
                currentSuperAdmin.getUserId(),
                canManageQuizzes,
                canViewResults
        );

        if (created) {
            request.setAttribute("success", "Semi-Admin created successfully! Share these login credentials:");
            request.setAttribute("createdAdminEmail", email.trim().toLowerCase());
            request.setAttribute("createdAdminPassword", password);
            request.setAttribute("createdAdminDepartment",
                    department != null && !department.trim().isEmpty() ? department.trim() : "General");
        } else {
            request.setAttribute("error", "Could not create Semi-Admin. An admin account with this email may already exist.");
        }
    }

    private void handleUpdatePermissions(HttpServletRequest request) {
        int adminId = parseId(request.getParameter("admin_id"));
        if (adminId <= 0) {
            request.setAttribute("error", "Invalid admin ID.");
            return;
        }
        boolean isActive = request.getParameter("isActive") != null;
        boolean canManageQuizzes = request.getParameter("canManageQuizzes") != null;
        boolean canViewResults = request.getParameter("canViewResults") != null;
        String department = request.getParameter("department");

        if (userService.updateAdminPermissions(adminId, isActive, canManageQuizzes, canViewResults, department)) {
            request.setAttribute("success", "Permissions updated successfully.");
        } else {
            request.setAttribute("error", "Unable to update permissions (only Semi-Admin accounts can be modified here).");
        }
    }

    private void handleResetPassword(HttpServletRequest request) {
        int adminId = parseId(request.getParameter("admin_id"));
        String newPassword = request.getParameter("new_password");
        if (adminId <= 0 || newPassword == null || newPassword.length() < 6 || newPassword.length() > 72) {
            request.setAttribute("error", "Valid admin ID and a password between 6 and 72 characters are required.");
            return;
        }
        if (userService.resetAdminPassword(adminId, newPassword)) {
            User updated = userService.getUserById(adminId);
            request.setAttribute("success", "Password updated for Semi-Admin. Share these login credentials:");
            if (updated != null) {
                request.setAttribute("createdAdminEmail", updated.getEmail());
                request.setAttribute("createdAdminPassword", newPassword);
                request.setAttribute("createdAdminDepartment",
                        updated.getDepartment() != null && !updated.getDepartment().trim().isEmpty()
                                ? updated.getDepartment().trim()
                                : "General");
            }
        } else {
            request.setAttribute("error", "Could not reset password.");
        }
    }

    private void handleDemote(HttpServletRequest request) {
        int adminId = parseId(request.getParameter("admin_id"));
        if (adminId <= 0) {
            request.setAttribute("error", "Invalid admin ID.");
            return;
        }
        if (userService.demoteSemiAdminToUser(adminId)) {
            request.setAttribute("success", "Admin privileges revoked (account converted to standard User).");
        } else {
            request.setAttribute("error", "Could not revoke admin privileges.");
        }
    }

    private int parseId(String value) {
        if (value == null || value.trim().isEmpty()) {
            return -1;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void renderPage(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<User> admins = userService.getAllAdmins();
        request.setAttribute("admins", admins);
        request.getRequestDispatcher("/WEB-INF/views/admin/manage-admins.jsp").forward(request, response);
    }
}
