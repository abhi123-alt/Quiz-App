<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Error | StudyTrack</title>
    <style>
        body {
            margin: 0; font-family: Arial, sans-serif; background: #f5f7fb; color: #1f2937;
            display: flex; align-items: center; justify-content: center; min-height: 100vh;
        }
        .card {
            background: white; padding: 36px; border-radius: 14px; max-width: 460px;
            width: 90%; text-align: center; box-shadow: 0 10px 30px rgba(0,0,0,0.08);
        }
        .code { font-size: 48px; font-weight: bold; color: #4f46e5; margin-bottom: 8px; }
        h1 { margin: 0 0 10px; font-size: 22px; }
        p { color: #6b7280; margin: 0 0 24px; line-height: 1.5; }
        .btn {
            display: inline-block; padding: 11px 22px; background: #4f46e5; color: white;
            text-decoration: none; border-radius: 8px; font-weight: bold;
        }
    </style>
</head>
<body>
<div class="card">
    <c:set var="status" value="${requestScope['jakarta.servlet.error.status_code']}"/>
    <div class="code">${not empty status ? status : 'Oops'}</div>
    <h1>Something went wrong</h1>
    <p>The requested action could not be completed. Please try again or return to the home page.</p>
    <a href="${pageContext.request.contextPath}/" class="btn">Back to Home</a>
</div>
</body>
</html>
