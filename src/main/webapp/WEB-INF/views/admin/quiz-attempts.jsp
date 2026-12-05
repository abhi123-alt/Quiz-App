<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Quiz Attempts | Admin</title>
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

        .quiz-banner {
            background: white; border-radius: 12px; padding: 22px 25px;
            box-shadow: 0 4px 18px rgba(0,0,0,0.05); margin-bottom: 22px;
            display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 15px;
        }
        .quiz-banner h2 { margin: 0 0 6px; font-size: 22px; }
        .quiz-meta { color: #6b7280; font-size: 14px; }

        .card {
            background: white; border-radius: 12px; padding: 25px;
            box-shadow: 0 4px 20px rgba(0,0,0,0.06);
        }
        .card h3 { margin: 0 0 18px; font-size: 18px; }

        .btn {
            display: inline-block; text-decoration: none; padding: 9px 14px;
            border-radius: 7px; font-size: 13px; border: none; cursor: pointer; font-weight: 500;
        }
        .btn-primary { background: #4f46e5; color: white; }
        .btn-secondary { background: #e5e7eb; color: #374151; }

        .table-wrapper { width: 100%; overflow-x: auto; }
        table { width: 100%; border-collapse: collapse; }
        th {
            text-align: left; padding: 13px 12px; background: #f9fafb; color: #6b7280;
            font-size: 12px; text-transform: uppercase; border-bottom: 1px solid #e5e7eb;
        }
        td { padding: 14px 12px; border-bottom: 1px solid #e5e7eb; vertical-align: middle; font-size: 14px; }
        tr:last-child td { border-bottom: none; }

        .user-email { color: #4f46e5; text-decoration: none; }
        .user-email:hover { text-decoration: underline; }
        .badge { display: inline-block; padding: 4px 10px; border-radius: 20px; font-size: 12px; font-weight: bold; }
        .category { background: #f3f4f6; color: #374151; }
        .difficulty { background: #fff7ed; color: #c2410c; }
        .rank-top { background: #fef3c7; color: #92400e; }

        .result { display: inline-block; padding: 5px 10px; border-radius: 20px; font-size: 12px; font-weight: bold; }
        .excellent { background: #dcfce7; color: #166534; }
        .good { background: #dbeafe; color: #1e40af; }
        .average { background: #fef9c3; color: #854d0e; }
        .poor { background: #fee2e2; color: #991b1b; }

        .empty { text-align: center; padding: 50px 20px; color: #6b7280; }

        @media (max-width: 700px) {
            .sidebar { position: relative; width: 100%; height: auto; }
            .main { margin-left: 0; padding: 20px; }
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
    <a href="${pageContext.request.contextPath}/admin/users" class="nav-link">Users</a>
    <a href="${pageContext.request.contextPath}/admin/quiz-results" class="nav-link active">Quiz Max Results</a>
    <c:if test="${user.superAdmin}">
        <a href="${pageContext.request.contextPath}/admin/admins" class="nav-link">Manage Admins</a>
    </c:if>
    <div class="nav-title" style="margin-top:25px;">Account</div>
    <a href="${pageContext.request.contextPath}/logout" class="nav-link">Logout</a>
</div>

<div class="main">
    <div class="topbar">
        <div>
            <h1>Quiz Attempts Ranking</h1>
            <p>All user attempts for this quiz, ranked from highest score to lowest.</p>
        </div>
        <div class="topbar-right">
            <a href="${pageContext.request.contextPath}/admin/quiz-results" class="btn btn-secondary">Back to Quiz Max Results</a>
            <div class="admin-name"><c:out value="${user.name}"/></div>
        </div>
    </div>

    <div class="quiz-banner">
        <div>
            <h2><c:out value="${quiz.title}"/></h2>
            <div class="quiz-meta">
                <span class="badge category"><c:out value="${quiz.category}"/></span>
                <span class="badge difficulty"><c:out value="${quiz.difficulty}"/></span>
                &nbsp;Time Limit: ${quiz.time_limit} min
            </div>
        </div>
        <div>
            <strong>Total Attempts: ${attempts != null ? attempts.size() : 0}</strong>
        </div>
    </div>

    <div class="card">
        <h3>User Results Leaderboard</h3>
        <c:choose>
            <c:when test="${not empty attempts}">
                <div class="table-wrapper">
                    <table>
                        <thead>
                        <tr>
                            <th scope="col">Rank</th>
                            <th scope="col">User Name</th>
                            <th scope="col">Gmail / Email</th>
                            <th scope="col">Score</th>
                            <th scope="col">Percentage</th>
                            <th scope="col">Date</th>
                            <th scope="col">Time</th>
                            <th scope="col">Result</th>
                            <th scope="col">Action</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="att" items="${attempts}" varStatus="status">
                            <tr>
                                <td>
                                    <c:choose>
                                        <c:when test="${status.count == 1}">
                                            <span class="badge rank-top">#1 Top</span>
                                        </c:when>
                                        <c:otherwise>
                                            #${status.count}
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td><strong><c:out value="${att.userName}"/></strong></td>
                                <td>
                                    <a href="${pageContext.request.contextPath}/admin/users?action=performance&user_id=${att.userId}"
                                       class="user-email">
                                        <c:out value="${att.userEmail}"/>
                                    </a>
                                </td>
                                <td><strong>${att.score}/${att.totalQuestions}</strong></td>
                                <td>
                                    <strong>
                                        <fmt:formatNumber value="${att.percentage}" maxFractionDigits="1" minFractionDigits="1"/>%
                                    </strong>
                                </td>
                                <td><fmt:formatDate value="${att.startedAt}" pattern="dd-MM-yyyy"/></td>
                                <td><fmt:formatDate value="${att.startedAt}" pattern="hh:mm a"/></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${att.percentage >= 80}">
                                            <span class="result excellent">Excellent</span>
                                        </c:when>
                                        <c:when test="${att.percentage >= 60}">
                                            <span class="result good">Good</span>
                                        </c:when>
                                        <c:when test="${att.percentage >= 40}">
                                            <span class="result average">Average</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="result poor">Needs Improvement</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <a href="${pageContext.request.contextPath}/admin/users?action=performance&user_id=${att.userId}"
                                       class="btn btn-primary">
                                        View User
                                    </a>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:when>
            <c:otherwise>
                <div class="empty">
                    <h3>No Attempts Yet</h3>
                    <p>No user has attempted this quiz yet.</p>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</div>

</body>
</html>
