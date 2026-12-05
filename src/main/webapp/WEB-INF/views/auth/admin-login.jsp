<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Admin Login | StudyTrack</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>

<body class="auth-page">
<div class="auth-container">
    <div class="auth-card">
        <div class="auth-logo">🛡️ <span>StudyTrack Admin</span></div>
        <h2>Admin Sign In</h2>
        <p class="auth-subtitle">Authorized administrators only</p>
        <c:if test="${not empty error}">
            <div class="error-message"><c:out value="${error}"/></div>
        </c:if>
        <c:if test="${not empty sessionScope.success}">
            <div class="success-message"><c:out value="${sessionScope.success}"/></div>
            <c:remove var="success" scope="session"/>
        </c:if>
        <form action="${pageContext.request.contextPath}/admin/login" method="post" autocomplete="off">
            <div style="position:absolute;left:-9999px;opacity:0;height:0;width:0;overflow:hidden;" aria-hidden="true">
                <label for="website">Website</label>
                <input type="text" id="website" name="website" tabindex="-1" autocomplete="off">
            </div>

            <div class="input-group">
                <label>Admin Email</label>
                <input type="email" name="email" value="<c:out value='${attemptedEmail}'/>" placeholder="Enter your admin email" maxlength="150" autocomplete="off" required>
            </div>

            <div class="input-group">
                <label>Password</label>
                <div class="password-box">
                    <input type="password" id="password" name="password" placeholder="Enter your password" maxlength="72" autocomplete="new-password" required>
                    <span class="toggle-password" onclick="togglePassword('password')">👁</span>
                </div>
            </div>

            <button type="submit" class="auth-btn">Sign In to Admin</button>
        </form>
        <div class="auth-bottom-text">Student / User?
            <a href="${pageContext.request.contextPath}/login">Go to User Login</a>
        </div>
    </div>
</div>
<script src="${pageContext.request.contextPath}/js/script.js"></script>
</body>
</html>
