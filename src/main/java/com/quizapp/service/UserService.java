package com.quizapp.service;

import com.quizapp.dao.UserDAO;
import com.quizapp.model.User;
import com.quizapp.util.PasswordUtil;

import java.util.List;

public class UserService {

    private final UserDAO userDAO = new UserDAO();

    public boolean register(User user) {
        if (user == null
                || user.getName() == null || user.getName().trim().isEmpty()
                || user.getEmail() == null || user.getEmail().trim().isEmpty()
                || user.getPassword() == null || user.getPassword().isEmpty()) {
            return false;
        }

        user.setName(user.getName().trim());
        user.setEmail(user.getEmail().trim().toLowerCase());
        // Public self-registration is strictly restricted to standard users.
        user.setRole("user");

        if (userDAO.getUserByEmail(user.getEmail(), "user") != null) {
            return false;
        }

        user.setPassword(PasswordUtil.hash(user.getPassword()));
        return userDAO.registerUser(user);
    }

    public User login(String email, String password, String role) {
        if (email == null || password == null || role == null) {
            return null;
        }

        email = email.trim().toLowerCase();
        role = role.trim().toLowerCase();
        if (email.isEmpty() || password.isEmpty() || role.isEmpty()) {
            return null;
        }

        User user = userDAO.getUserByEmail(email, role);
        return verifyAndUpgradePassword(user, password);
    }

    public User loginAdmin(String email, String password) {
        if (email == null || password == null) {
            return null;
        }
        email = email.trim().toLowerCase();
        if (email.isEmpty() || password.isEmpty()) {
            return null;
        }

        User admin = userDAO.getAdminByEmail(email);
        return verifyAndUpgradePassword(admin, password);
    }

    private User verifyAndUpgradePassword(User user, String rawPassword) {
        if (user == null || !user.isActive() || !PasswordUtil.verify(rawPassword, user.getPassword())) {
            return null;
        }

        // Transparently upgrade legacy plaintext passwords to BCrypt upon successful login.
        if (!PasswordUtil.isBcryptHash(user.getPassword())) {
            String hashed = PasswordUtil.hash(rawPassword);
            if (userDAO.updatePasswordHash(user.getUserId(), hashed)) {
                user.setPassword(hashed);
            }
        }
        return user;
    }

    public boolean createSemiAdmin(String name, String email, String rawPassword, String department,
                                   int appointedByAdminId, boolean canManageQuizzes, boolean canViewResults) {
        if (name == null || name.trim().isEmpty()
                || email == null || email.trim().isEmpty()
                || rawPassword == null || rawPassword.length() < 6
                || appointedByAdminId <= 0) {
            return false;
        }

        String normalizedEmail = email.trim().toLowerCase();
        if (userDAO.getAdminByEmail(normalizedEmail) != null) {
            return false;
        }

        User semiAdmin = new User();
        semiAdmin.setName(name.trim());
        semiAdmin.setEmail(normalizedEmail);
        semiAdmin.setPassword(PasswordUtil.hash(rawPassword));
        semiAdmin.setRole("admin");
        semiAdmin.setActive(true);
        semiAdmin.setCanManageQuizzes(canManageQuizzes);
        semiAdmin.setCanViewResults(canViewResults);
        semiAdmin.setDepartment(department != null && !department.trim().isEmpty() ? department.trim() : "General");
        semiAdmin.setAppointedBy(appointedByAdminId);

        return userDAO.createSemiAdmin(semiAdmin);
    }

    public List<User> getAllAdmins() {
        return userDAO.getAllAdmins();
    }

    public boolean updateAdminPermissions(int adminId, boolean isActive, boolean canManageQuizzes,
                                          boolean canViewResults, String department) {
        String cleanDept = department != null && !department.trim().isEmpty() ? department.trim() : "General";
        return userDAO.updateAdminPermissions(adminId, isActive, canManageQuizzes, canViewResults, cleanDept);
    }

    public boolean resetAdminPassword(int adminId, String newRawPassword) {
        if (newRawPassword == null || newRawPassword.length() < 6) {
            return false;
        }
        User target = userDAO.getUserById(adminId);
        if (target == null || !target.isSemiAdmin()) {
            return false;
        }
        return userDAO.updatePasswordHash(adminId, PasswordUtil.hash(newRawPassword));
    }

    public boolean demoteSemiAdminToUser(int adminId) {
        return userDAO.demoteSemiAdminToUser(adminId);
    }

    public boolean setStandardUserActive(int userId, boolean active) {
        if (userId <= 0) {
            return false;
        }
        return userDAO.updateStandardUserActiveStatus(userId, active);
    }

    public boolean updateProfile(int user_id, String name, String email, String password) {
        if (name == null || name.trim().isEmpty()
                || email == null || email.trim().isEmpty()
                || password == null || password.isEmpty()) {
            return false;
        }
        User existing = userDAO.getUserById(user_id);
        if (existing == null) {
            return false;
        }
        String cleanEmail = email.trim().toLowerCase();
        User emailOwner = userDAO.getUserByEmail(cleanEmail, existing.getRole());
        if (emailOwner != null && emailOwner.getUserId() != user_id) {
            return false;
        }
        String storedPassword = PasswordUtil.isBcryptHash(password)
                ? password
                : PasswordUtil.hash(password);
        return userDAO.updateProfile(user_id, name.trim(), cleanEmail, storedPassword);
    }

    public User getUserById(int user_id) {
        return userDAO.getUserById(user_id);
    }
}
