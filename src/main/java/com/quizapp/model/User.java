package com.quizapp.model;

public class User {
    private int user_id;
    private String name;
    private String email;
    private String password;
    private String role;
    private boolean isActive = true;
    private boolean canManageQuizzes = true;
    private boolean canViewResults = true;
    private String department;
    private Integer appointedBy;

    public User() {
    }

    public User(String name, String email, String password, String role) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    public User(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public int getUserId() {
        return user_id;
    }

    public void setUserId(int user_id) {
        this.user_id = user_id;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public boolean isCanManageQuizzes() {
        return canManageQuizzes;
    }

    public void setCanManageQuizzes(boolean canManageQuizzes) {
        this.canManageQuizzes = canManageQuizzes;
    }

    public boolean isCanViewResults() {
        return canViewResults;
    }

    public void setCanViewResults(boolean canViewResults) {
        this.canViewResults = canViewResults;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public Integer getAppointedBy() {
        return appointedBy;
    }

    public void setAppointedBy(Integer appointedBy) {
        this.appointedBy = appointedBy;
    }

    public boolean isSuperAdmin() {
        return role != null && "super_admin".equalsIgnoreCase(role.trim());
    }

    public boolean isSemiAdmin() {
        return role != null && "admin".equalsIgnoreCase(role.trim());
    }

    public boolean isAnyAdmin() {
        return isSuperAdmin() || isSemiAdmin();
    }

    public String getRoleDisplayName() {
        if (isSuperAdmin()) {
            return "Super Admin";
        }
        if (isSemiAdmin()) {
            return "Semi Admin";
        }
        return "User";
    }
}
