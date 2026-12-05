<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>User Performance | Admin</title>
    <style>
        * { box-sizing: border-box; }
        body { margin: 0; font-family: Arial, sans-serif; background: #f5f7fb; color: #1f2937; }

        .sidebar {
            position: fixed; left: 0; top: 0; width: 240px; height: 100vh;
            background: #111827; padding: 25px 15px; color: white;
        }
        .logo { font-size: 22px; font-weight: bold; padding: 0 12px; margin-bottom: 35px; }
        .logo span { color: #818cf8; }
        .nav-title { font-size: 11px; text-transform: uppercase; color: #9ca3af; padding: 0 12px; margin-bottom: 10px; }
        .nav-link {
            display: block; text-decoration: none; color: #d1d5db;
            padding: 12px; border-radius: 7px; margin-bottom: 5px; font-size: 14px;
        }
        .nav-link:hover { background: #1f2937; color: white; }
        .nav-link.active { background: #4f46e5; color: white; }

        .main { margin-left: 240px; padding: 35px; }
        .topbar {
            display: flex; justify-content: space-between; align-items: center;
            gap: 15px; margin-bottom: 25px; flex-wrap: wrap;
        }
        .topbar h1 { margin: 0 0 7px; font-size: 28px; }
        .topbar p { margin: 0; color: #6b7280; }
        .topbar-right { display: flex; align-items: center; gap: 10px; flex-wrap: wrap; }
        .admin-name {
            background: white; padding: 10px 15px; border-radius: 8px;
            box-shadow: 0 3px 12px rgba(0,0,0,0.05); font-size: 14px;
        }

        .user-banner {
            background: white; border-radius: 12px; padding: 22px 25px;
            box-shadow: 0 4px 18px rgba(0,0,0,0.05); margin-bottom: 22px;
            display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 15px;
        }
        .user-banner h2 { margin: 0 0 6px; font-size: 22px; }
        .user-banner .gmail { color: #4f46e5; font-size: 15px; font-weight: 500; }

        .stats {
            display: grid; grid-template-columns: repeat(4, 1fr); gap: 20px; margin-bottom: 25px;
        }
        .stat-card {
            background: white; padding: 20px; border-radius: 12px;
            box-shadow: 0 4px 18px rgba(0,0,0,0.05);
        }
        .stat-title { color: #6b7280; font-size: 13px; margin-bottom: 8px; }
        .stat-value { font-size: 26px; font-weight: bold; }

        .card {
            background: white; border-radius: 12px; padding: 25px;
            box-shadow: 0 4px 20px rgba(0,0,0,0.06);
        }
        .card h3 { margin: 0 0 18px; font-size: 18px; }

        .btn {
            display: inline-block; text-decoration: none; padding: 10px 16px;
            border-radius: 7px; font-size: 13px; border: none; cursor: pointer; font-weight: 500;
        }
        .btn-primary { background: #4f46e5; color: white; }
        .btn-secondary { background: #e5e7eb; color: #374151; }
        .btn-secondary:hover { background: #d1d5db; }

        .table-wrapper { width: 100%; overflow-x: auto; }
        table { width: 100%; border-collapse: collapse; }
        th {
            text-align: left; padding: 13px 12px; background: #f9fafb; color: #6b7280;
            font-size: 12px; text-transform: uppercase; border-bottom: 1px solid #e5e7eb;
        }
        td { padding: 14px 12px; border-bottom: 1px solid #e5e7eb; vertical-align: middle; font-size: 14px; }
        tr:last-child td { border-bottom: none; }

        .quiz-title { font-weight: bold; }
        .badge {
            display: inline-block; padding: 4px 10px; border-radius: 20px;
            font-size: 12px; font-weight: bold;
        }
        .category { background: #f3f4f6; color: #374151; }
        .difficulty { background: #fff7ed; color: #c2410c; }
        .role-badge { background: #eef2ff; color: #4338ca; }

        .result { display: inline-block; padding: 5px 10px; border-radius: 20px; font-size: 12px; font-weight: bold; }
        .excellent { background: #dcfce7; color: #166534; }
        .good { background: #dbeafe; color: #1e40af; }
        .average { background: #fef9c3; color: #854d0e; }
        .poor { background: #fee2e2; color: #991b1b; }

        .empty { text-align: center; padding: 50px 20px; color: #6b7280; }

        @media (max-width: 1000px) {
            .stats { grid-template-columns: repeat(2, 1fr); }
        }
        @media (max-width: 700px) {
            .sidebar { position: relative; width: 100%; height: auto; }
            .main { margin-left: 0; padding: 20px; }
            .stats { grid-template-columns: 1fr; }
        }
    </style>
</head>
<body>

<div class="sidebar">
    <div class="logo">Online<span>Quiz</span></div>
    <div class="nav-title">Administration</div>
    <a href="${pageContext.request.contextPath}/admin/dashboard" class="nav-link">Dashboard</a>
    <c:if test="${user.superAdmin || user.canManageQuizzes}">
        <a href="${pageContext.request.contextPath}/admin/quizzes?action=list" class="nav-link">Manage Quizzes</a>
        <a href="${pageContext.request.contextPath}/admin/quizzes?action=add" class="nav-link">Create Quiz</a>
    </c:if>
    <a href="${pageContext.request.contextPath}/admin/users" class="nav-link active">Users</a>
    <a href="${pageContext.request.contextPath}/admin/quiz-results" class="nav-link">Quiz Max Results</a>
    <c:if test="${user.superAdmin}">
        <a href="${pageContext.request.contextPath}/admin/admins" class="nav-link">Manage Admins</a>
    </c:if>
    <div class="nav-title" style="margin-top:25px;">Account</div>
    <a href="${pageContext.request.contextPath}/logout" class="nav-link">Logout</a>
</div>

<div class="main">
    <div class="topbar">
        <div>
            <h1>User Performance</h1>
            <p>Detailed quiz results and performance history for this user.</p>
        </div>
        <div class="topbar-right">
            <a href="${pageContext.request.contextPath}/admin/users" class="btn btn-secondary">Back to All Users</a>
            <div class="admin-name"><c:out value="${user.name}"/></div>
        </div>
    </div>

    <div class="user-banner">
        <div>
            <h2><c:out value="${targetUser.name}"/></h2>
            <div class="gmail"><c:out value="${targetUser.email}"/></div>
        </div>
        <div>
            <span class="badge role-badge">Role: <c:out value="${targetUser.role}"/></span>
        </div>
    </div>

    <div class="stats">
        <div class="stat-card">
            <div class="stat-title">Total Attempts</div>
            <div class="stat-value">${targetUser.totalAttempts}</div>
        </div>
        <div class="stat-card">
            <div class="stat-title">Best Score (%)</div>
            <div class="stat-value">
                <fmt:formatNumber value="${targetUser.bestPercentage}" maxFractionDigits="1" minFractionDigits="1"/>%
            </div>
        </div>
        <div class="stat-card">
            <div class="stat-title">Average Score (%)</div>
            <div class="stat-value">
                <fmt:formatNumber value="${targetUser.averagePercentage}" maxFractionDigits="1" minFractionDigits="1"/>%
            </div>
        </div>
        <div class="stat-card">
            <div class="stat-title">Highest Raw Score</div>
            <div class="stat-value">${targetUser.maxScore}</div>
        </div>
    </div>

    <div class="card">
        <h3>All Quiz Attempts &amp; Results</h3>
        <c:choose>
            <c:when test="${not empty history}">
                <div class="table-wrapper">
                    <table>
                        <thead>
                        <tr>
                            <th scope="col">#</th>
                            <th scope="col">Quiz</th>
                            <th scope="col">Category</th>
                            <th scope="col">Difficulty</th>
                            <th scope="col">Score</th>
                            <th scope="col">Percentage</th>
                            <th scope="col">Date</th>
                            <th scope="col">Time</th>
                            <th scope="col">Result</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="item" items="${history}" varStatus="status">
                            <tr>
                                <td>${status.count}</td>
                                <td class="quiz-title"><c:out value="${item.title}"/></td>
                                <td><span class="badge category"><c:out value="${item.category}"/></span></td>
                                <td><span class="badge difficulty"><c:out value="${item.difficulty}"/></span></td>
                                <td><strong>${item.score}/${item.total_questions}</strong></td>
                                <td>
                                    <strong>
                                        <fmt:formatNumber value="${item.percentage}" maxFractionDigits="1" minFractionDigits="1"/>%
                                    </strong>
                                </td>
                                <td><fmt:formatDate value="${item.started_at}" pattern="dd-MM-yyyy"/></td>
                                <td><fmt:formatDate value="${item.started_at}" pattern="hh:mm a"/></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${item.percentage >= 80}">
                                            <span class="result excellent">Excellent</span>
                                        </c:when>
                                        <c:when test="${item.percentage >= 60}">
                                            <span class="result good">Good</span>
                                        </c:when>
                                        <c:when test="${item.percentage >= 40}">
                                            <span class="result average">Average</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="result poor">Needs Improvement</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:when>
            <c:otherwise>
                <div class="empty">
                    <h3>No Quiz Attempts Yet</h3>
                    <p>This user has not attempted any quizzes yet.</p>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</div>

</body>
</html>
