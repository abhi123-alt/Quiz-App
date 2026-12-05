<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Quiz-Wise Maximum Results | Admin</title>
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

        .search-bar {
            display: flex; gap: 10px; margin-bottom: 20px; flex-wrap: wrap;
        }
        .search-bar input {
            flex: 1; min-width: 240px; padding: 11px 14px;
            border: 1px solid #d1d5db; border-radius: 8px; font-size: 14px;
        }
        .search-bar input:focus { outline: none; border-color: #4f46e5; }

        .btn {
            display: inline-block; text-decoration: none; padding: 9px 14px;
            border-radius: 7px; font-size: 13px; border: none; cursor: pointer; font-weight: 500;
        }
        .btn-primary { background: #4f46e5; color: white; }
        .btn-primary:hover { background: #4338ca; }
        .btn-secondary { background: #e5e7eb; color: #374151; }
        .btn-secondary:hover { background: #d1d5db; }
        .btn-light { background: #eef2ff; color: #4338ca; }
        .btn-light:hover { background: #e0e7ff; }

        .table-wrapper { width: 100%; overflow-x: auto; }
        table { width: 100%; border-collapse: collapse; }
        th {
            text-align: left; padding: 13px 12px; background: #f9fafb; color: #6b7280;
            font-size: 12px; text-transform: uppercase; border-bottom: 1px solid #e5e7eb;
        }
        td { padding: 14px 12px; border-bottom: 1px solid #e5e7eb; vertical-align: middle; font-size: 14px; }
        tr:last-child td { border-bottom: none; }
        tr:hover td { background: #f9fafb; }

        .quiz-title { font-weight: bold; font-size: 15px; color: #111827; }
        .quiz-desc { color: #6b7280; font-size: 12px; margin-top: 3px; max-width: 240px; }

        .badge {
            display: inline-block; padding: 4px 10px; border-radius: 20px;
            font-size: 12px; font-weight: bold;
        }
        .category { background: #f3f4f6; color: #374151; }
        .difficulty { background: #fff7ed; color: #c2410c; }
        .max-badge {
            display: inline-block; padding: 5px 10px; border-radius: 8px;
            background: #dcfce7; color: #166534; font-weight: bold; font-size: 13px;
        }
        .no-attempts { color: #9ca3af; font-style: italic; font-size: 13px; }

        .top-scorer-item { margin-bottom: 6px; }
        .top-scorer-item:last-child { margin-bottom: 0; }
        .top-scorer-name { font-weight: bold; color: #111827; }
        .top-scorer-email { color: #4f46e5; text-decoration: none; font-size: 12px; display: inline-block; }
        .top-scorer-email:hover { text-decoration: underline; }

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
            <h1>Quiz-Wise Maximum Results</h1>
            <p>See every quiz, its maximum score, and the highest-scoring user(s).</p>
        </div>
        <div class="topbar-right">
            <a href="${pageContext.request.contextPath}/admin/dashboard" class="btn btn-secondary">Back to Dashboard</a>
            <div class="admin-name"><c:out value="${user.name}"/></div>
        </div>
    </div>

    <div class="stats">
        <div class="stat-card">
            <div class="stat-title">Total Quizzes</div>
            <div class="stat-value">${quizResults != null ? quizResults.size() : 0}</div>
        </div>
        <div class="stat-card">
            <div class="stat-title">Quizzes Attempted</div>
            <div class="stat-value">${attemptedQuizzes != null ? attemptedQuizzes : 0}</div>
        </div>
        <div class="stat-card">
            <div class="stat-title">Total Attempts</div>
            <div class="stat-value">${totalAttemptsCount != null ? totalAttemptsCount : 0}</div>
        </div>
        <div class="stat-card">
            <div class="stat-title">Overall Highest %</div>
            <div class="stat-value">
                <fmt:formatNumber value="${highestPercentage != null ? highestPercentage : 0}" maxFractionDigits="1" minFractionDigits="1"/>%
            </div>
        </div>
    </div>

    <div class="card">
        <form class="search-bar" method="get" action="${pageContext.request.contextPath}/admin/quiz-results">
            <input type="text" id="quizSearchInput" name="search"
                   value="<c:out value='${search}'/>"
                   placeholder="Search quizzes by title or category..."
                   onkeyup="filterQuizzesTable()">
            <button type="submit" class="btn btn-primary">Search</button>
            <c:if test="${not empty search}">
                <a href="${pageContext.request.contextPath}/admin/quiz-results" class="btn btn-secondary">Reset</a>
            </c:if>
        </form>

        <c:choose>
            <c:when test="${not empty quizResults}">
                <div class="table-wrapper">
                    <table id="quizResultsTable">
                        <thead>
                        <tr>
                            <th scope="col">ID</th>
                            <th scope="col">Quiz</th>
                            <th scope="col">Category</th>
                            <th scope="col">Difficulty</th>
                            <th scope="col">Attempts</th>
                            <th scope="col">Avg Score</th>
                            <th scope="col">Maximum Result</th>
                            <th scope="col">Highest Scoring User</th>
                            <th scope="col">Actions</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="qr" items="${quizResults}">
                            <tr class="quiz-row" data-search="<c:out value='${qr.title}'/> <c:out value='${qr.category}'/>">
                                <td>${qr.quizId}</td>
                                <td>
                                    <div class="quiz-title"><c:out value="${qr.title}"/></div>
                                    <c:if test="${not empty qr.description}">
                                        <div class="quiz-desc"><c:out value="${qr.description}"/></div>
                                    </c:if>
                                </td>
                                <td><span class="badge category"><c:out value="${qr.category}"/></span></td>
                                <td><span class="badge difficulty"><c:out value="${qr.difficulty}"/></span></td>
                                <td>${qr.totalAttempts}</td>
                                <td>
                                    <c:choose>
                                        <c:when test="${qr.totalAttempts > 0}">
                                            <fmt:formatNumber value="${qr.averagePercentage}" maxFractionDigits="1" minFractionDigits="1"/>%
                                        </c:when>
                                        <c:otherwise>
                                            <span class="no-attempts">—</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${qr.totalAttempts > 0}">
                                            <span class="max-badge">
                                                ${qr.maxScore}<c:if test="${qr.maxTotalQuestions > 0}">/${qr.maxTotalQuestions}</c:if>
                                                (<fmt:formatNumber value="${qr.maxPercentage}" maxFractionDigits="1" minFractionDigits="1"/>%)
                                            </span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="no-attempts">No attempts yet</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${not empty qr.topScorers}">
                                            <c:forEach var="scorer" items="${qr.topScorers}">
                                                <div class="top-scorer-item">
                                                    <div class="top-scorer-name"><c:out value="${scorer.name}"/></div>
                                                    <a href="${pageContext.request.contextPath}/admin/users?action=performance&user_id=${scorer.userId}"
                                                       class="top-scorer-email">
                                                        <c:out value="${scorer.email}"/>
                                                    </a>
                                                </div>
                                            </c:forEach>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="no-attempts">No attempts yet</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <a href="${pageContext.request.contextPath}/admin/quiz-results?quiz_id=${qr.quizId}"
                                       class="btn btn-light">
                                        View All Attempts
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
                    <h3>No Quizzes Found</h3>
                    <p>No quizzes matched your search or none exist in the system yet.</p>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<script>
    function filterQuizzesTable() {
        var input = document.getElementById("quizSearchInput");
        if (!input) return;
        var filter = input.value.toLowerCase().trim();
        var rows = document.querySelectorAll("#quizResultsTable .quiz-row");
        rows.forEach(function (row) {
            var text = (row.getAttribute("data-search") || "").toLowerCase();
            row.style.display = text.indexOf(filter) !== -1 ? "" : "none";
        });
    }
</script>

</body>
</html>
