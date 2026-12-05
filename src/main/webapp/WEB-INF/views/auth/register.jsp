<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <title>Create Account | StudyTrack</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="auth-page">
<div class="auth-container">
    <div class="auth-card register-card">
        <div class="auth-logo">🎓 <span>StudyTrack</span></div>
        <h2>Create Your Account 🚀</h2>
        <p class="auth-subtitle">Start your study journey today</p>
        <c:if test="${not empty error}">
            <div class="error-message"><c:out value="${error}"/></div>
        </c:if>
        <c:if test="${not empty success}">
            <div class="success-message"><c:out value="${success}"/></div>
        </c:if>
        <form action="${pageContext.request.contextPath}/register" method="post" onsubmit="return validateForm()">
            <div style="position:absolute;left:-9999px;opacity:0;height:0;width:0;overflow:hidden;" aria-hidden="true">
                <label for="website">Website</label>
                <input type="text" id="website" name="website" tabindex="-1" autocomplete="off">
            </div>

            <div class="input-group">
                <label>Full Name</label>
                <input type="text" name="name" placeholder="Enter your full name" maxlength="100" required>
            </div>
            <div class="input-group">
                <label>Email Address</label>
                <input type="email" name="email" id="email" placeholder="Enter your email" maxlength="150" required>
            </div>

            <div class="input-group">
                <label>Password</label>
                <div class="password-box">
                    <input type="password" id="password" name="password" placeholder="Create password (6-72 chars)" minlength="6" maxlength="72" required>
                    <span class="toggle-password" onclick="togglePassword('password')">👁</span>
                </div>
            </div>

            <div class="input-group">
                <label>Confirm Password</label>
                <div class="password-box">
                    <input type="password" id="confirmPassword" name="confirmPassword" placeholder="Confirm password" minlength="6" maxlength="72" required>
                    <span class="toggle-password" onclick="togglePassword('confirmPassword')">👁</span>
                </div>
            </div>

            <button type="submit" class="auth-btn">Create Account</button>
        </form>
        <div class="auth-bottom-text">Already have an account? <a href="${pageContext.request.contextPath}/login">Login</a></div>
    </div>
</div>
<script src="${pageContext.request.contextPath}/js/script.js"></script>
</body>
</html>
