package com.quizapp.dao;

import com.quizapp.model.User;
import com.quizapp.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    private static final String INSERT_USER =
            "INSERT INTO users (name, email, password, role, created_at) VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP)";
    private static final String USER_COLUMNS =
            "user_id, name, email, password, role, is_active, can_manage_quizzes, can_view_results, department, appointed_by";
    private static final String GET_USER_BY_EMAIL =
            "SELECT " + USER_COLUMNS + " FROM users " +
                    "WHERE LOWER(TRIM(email)) = LOWER(?) AND LOWER(TRIM(role)) = LOWER(?)";
    private static final String GET_ADMIN_BY_EMAIL =
            "SELECT " + USER_COLUMNS + " FROM users " +
                    "WHERE LOWER(TRIM(email)) = LOWER(?) AND LOWER(TRIM(role)) IN ('admin', 'super_admin') " +
                    "ORDER BY CASE WHEN LOWER(TRIM(role)) = 'super_admin' THEN 0 ELSE 1 END LIMIT 1";

    public boolean registerUser(User user) {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_USER)) {
            statement.setString(1, user.getName());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPassword());
            statement.setString(4, user.getRole() != null && !user.getRole().isBlank() ? user.getRole() : "user");
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean createSemiAdmin(User admin) {
        String sql = """
                INSERT INTO users
                (name, email, password, role, is_active, can_manage_quizzes, can_view_results, department, appointed_by, created_at)
                VALUES (?, ?, ?, 'admin', ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)
                """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, admin.getName());
            ps.setString(2, admin.getEmail());
            ps.setString(3, admin.getPassword());
            ps.setBoolean(4, admin.isActive());
            ps.setBoolean(5, admin.isCanManageQuizzes());
            ps.setBoolean(6, admin.isCanViewResults());
            ps.setString(7, admin.getDepartment());
            if (admin.getAppointedBy() != null) {
                ps.setInt(8, admin.getAppointedBy());
            } else {
                ps.setNull(8, java.sql.Types.INTEGER);
            }
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public User getUserByEmail(String email, String role) {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(GET_USER_BY_EMAIL)) {
            statement.setString(1, email);
            statement.setString(2, role);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public User getAdminByEmail(String email) {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(GET_ADMIN_BY_EMAIL)) {
            statement.setString(1, email);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<User> getAllAdmins() {
        List<User> admins = new ArrayList<>();
        String sql = "SELECT " + USER_COLUMNS + " FROM users " +
                "WHERE LOWER(TRIM(role)) IN ('admin', 'super_admin') " +
                "ORDER BY CASE WHEN LOWER(TRIM(role)) = 'super_admin' THEN 0 ELSE 1 END, user_id ASC";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                admins.add(mapUser(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return admins;
    }

    public boolean updateAdminPermissions(int adminId, boolean isActive, boolean canManageQuizzes,
                                          boolean canViewResults, String department) {
        String sql = """
                UPDATE users
                SET is_active = ?,
                    can_manage_quizzes = ?,
                    can_view_results = ?,
                    department = ?
                WHERE user_id = ?
                  AND LOWER(TRIM(role)) = 'admin'
                """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setBoolean(1, isActive);
            ps.setBoolean(2, canManageQuizzes);
            ps.setBoolean(3, canViewResults);
            ps.setString(4, department);
            ps.setInt(5, adminId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean demoteSemiAdminToUser(int adminId) {
        String sql = """
                UPDATE users
                SET role = 'user',
                    is_active = true,
                    can_manage_quizzes = false,
                    can_view_results = false
                WHERE user_id = ?
                  AND LOWER(TRIM(role)) = 'admin'
                """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, adminId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Soft-deletes (deactivates) or restores (activates) a standard user account
     * while preserving their account record and quiz attempt history.
     * Admin and Super Admin accounts are explicitly excluded.
     */
    public boolean updateStandardUserActiveStatus(int userId, boolean active) {
        String sql = """
                UPDATE users
                SET is_active = ?
                WHERE user_id = ?
                  AND COALESCE(LOWER(TRIM(role)), 'user') NOT IN ('admin', 'super_admin')
                """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateProfile(int user_id, String name, String email, String password) {
        String sql = """
                UPDATE users
                SET name = ?,
                    email = ?,
                    password = ?
                WHERE user_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, password);
            ps.setInt(4, user_id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean updatePasswordHash(int userId, String passwordHash) {
        String sql = "UPDATE users SET password = ? WHERE user_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, passwordHash);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public User getUserById(int user_id) {
        String sql = "SELECT " + USER_COLUMNS + " FROM users WHERE user_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, user_id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private User mapUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setName(rs.getString("name"));
        user.setEmail(rs.getString("email"));
        user.setPassword(rs.getString("password"));
        user.setRole(rs.getString("role"));
        user.setActive(rs.getBoolean("is_active"));
        user.setCanManageQuizzes(rs.getBoolean("can_manage_quizzes"));
        user.setCanViewResults(rs.getBoolean("can_view_results"));
        user.setDepartment(rs.getString("department"));
        int appointed = rs.getInt("appointed_by");
        user.setAppointedBy(rs.wasNull() ? null : appointed);
        return user;
    }
}
