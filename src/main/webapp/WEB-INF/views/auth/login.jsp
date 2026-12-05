<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Login | StudyTrack</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>

<body class="auth-page">
<div class="auth-container">
    <div class="auth-card">
        <div class="auth-logo">🎓 <span>StudyTrack</span></div>
        <h2>Welcome Back 👋</h2>
        <p class="auth-subtitle">Continue your study journey</p>
        <c:if test="${not empty error}">
            <div class="error-message"><c:out value="${error}"/></div>
        </c:if>
        <c:if test="${not empty sessionScope.success}">
            <div class="success-message"><c:out value="${sessionScope.success}"/></div>
            <c:remove var="success" scope="session"/>
        </c:if>
        <form action="${pageContext.request.contextPath}/login" method="post">
            <div style="position:absolute;left:-9999px;opacity:0;height:0;width:0;overflow:hidden;" aria-hidden="true">
                <label for="website">Website</label>
                <input type="text" id="website" name="website" tabindex="-1" autocomplete="off">
            </div>

            <div class="input-group">
                <label>Email Address</label>
                <input type="email" name="email" placeholder="Enter your email" maxlength="150" required>
            </div>

            <div class="input-group">
                <label>Password</label>
                <div class="password-box">
                    <input type="password" id="password" name="password" placeholder="Enter your password" maxlength="72" required>
                    <span class="toggle-password" onclick="togglePassword('password')">👁</span>
                </div>
            </div>

            <button type="submit" class="auth-btn">Login</button>
        </form>
        <div class="auth-bottom-text">Don't have an account?
            <a href="${pageContext.request.contextPath}/register">Register</a>
        </div>
        <div class="auth-bottom-text" style="margin-top:8px;font-size:13px;">
            Administrator? <a href="${pageContext.request.contextPath}/admin/login">Admin Login</a>
        </div>
    </div>
</div>
<script src="${pageContext.request.contextPath}/js/script.js"></script>
</body>
</html>
