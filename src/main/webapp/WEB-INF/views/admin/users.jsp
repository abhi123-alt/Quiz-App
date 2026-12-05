<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Users &amp; Performance | Admin</title>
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
            display: grid; grid-template-columns: repeat(3, 1fr); gap: 20px; margin-bottom: 25px;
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
            display: inline-block; text-decoration: none; padding: 10px 16px;
            border-radius: 7px; font-size: 13px; border: none; cursor: pointer; font-weight: 500;
        }
        .btn-primary { background: #4f46e5; color: white; }
        .btn-primary:hover { background: #4338ca; }
        .btn-secondary { background: #e5e7eb; color: #374151; }
        .btn-secondary:hover { background: #d1d5db; }
        .btn-danger { background: #fee2e2; color: #dc2626; }
        .btn-danger:hover { background: #fecaca; }
        .btn-restore { background: #dcfce7; color: #166534; }
        .btn-restore:hover { background: #bbf7d0; }
        .status-active { background: #dcfce7; color: #166534; }
        .status-deleted { background: #fee2e2; color: #991b1b; }
        .alert-success {
            background: #ecfdf5; color: #065f46; border: 1px solid #a7f3d0;
            padding: 14px 16px; border-radius: 8px; margin-bottom: 18px;
        }
        .alert-error {
            background: #fee2e2; color: #991b1b; border: 1px solid #fecaca;
            padding: 14px 16px; border-radius: 8px; margin-bottom: 18px;
        }

        .table-wrapper { width: 100%; overflow-x: auto; }
        table { width: 100%; border-collapse: collapse; }
        th {
            text-align: left; padding: 13px 12px; background: #f9fafb; color: #6b7280;
            font-size: 12px; text-transform: uppercase; border-bottom: 1px solid #e5e7eb;
        }
        td { padding: 14px 12px; border-bottom: 1px solid #e5e7eb; vertical-align: middle; font-size: 14px; }
        tr:last-child td { border-bottom: none; }
        tr:hover td { background: #f9fafb; }

        .user-name { font-weight: bold; color: #111827; }
        .user-email { color: #4f46e5; text-decoration: none; font-size: 13px; }
        .user-email:hover { text-decoration: underline; }

        .badge {
            display: inline-block; padding: 4px 10px; border-radius: 20px;
            font-size: 12px; font-weight: bold;
        }
        .role-admin { background: #eef2ff; color: #4338ca; }
        .role-user { background: #ecfdf5; color: #047857; }
        .score-pill { background: #f3f4f6; color: #1f2937; padding: 4px 10px; border-radius: 6px; font-weight: bold; }

        .empty { text-align: center; padding: 50px 20px; color: #6b7280; }

        @media (max-width: 1000px) {
            .stats { grid-template-columns: 1fr; }
        }
        @media (max-width: 700px) {
            .sidebar { position: relative; width: 100%; height: auto; }
            .main { margin-left: 0; padding: 20px; }
        }
    </style>
</head>
<body>

<div class="sidebar">
    <div class="logo">Study<span>Track</span></div>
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
            <h1>Users &amp; Performance</h1>
            <p>Search users by their Gmail and click any user to inspect all their quiz results.</p>
        </div>
        <div class="topbar-right">
            <a href="${pageContext.request.contextPath}/admin/dashboard" class="btn btn-secondary">Back to Dashboard</a>
            <div class="admin-name"><c:out value="${user.name}"/></div>
        </div>
    </div>

    <div class="stats">
        <div class="stat-card">
            <div class="stat-title">Users Found</div>
            <div class="stat-value">${users != null ? users.size() : 0}</div>
        </div>
        <div class="stat-card">
            <div class="stat-title">Users With Attempts</div>
            <div class="stat-value">${activeUsersCount != null ? activeUsersCount : 0}</div>
        </div>
        <div class="stat-card">
            <div class="stat-title">Total Quiz Attempts</div>
            <div class="stat-value">${totalAttemptsCount != null ? totalAttemptsCount : 0}</div>
        </div>
    </div>

    <c:if test="${not empty sessionScope.userError}">
        <div class="alert-error"><c:out value="${sessionScope.userError}"/></div>
        <c:remove var="userError" scope="session"/>
    </c:if>
    <c:if test="${not empty sessionScope.userSuccess}">
        <div class="alert-success"><c:out value="${sessionScope.userSuccess}"/></div>
        <c:remove var="userSuccess" scope="session"/>
    </c:if>

    <div class="card">
        <form class="search-bar" method="get" action="${pageContext.request.contextPath}/admin/users">
            <input type="text" id="userSearchInput" name="search"
                   value="<c:out value='${search}'/>"
                   placeholder="Search user by Gmail (e.g. name@gmail.com) or full name..."
                   onkeyup="filterUsersTable()">
            <button type="submit" class="btn btn-primary">Search</button>
            <c:if test="${not empty search}">
                <a href="${pageContext.request.contextPath}/admin/users" class="btn btn-secondary">Reset</a>
            </c:if>
        </form>

        <c:choose>
            <c:when test="${not empty users}">
                <div class="table-wrapper">
                    <table id="usersTable">
                        <thead>
                        <tr>
                            <th scope="col">ID</th>
                            <th scope="col">Name</th>
                            <th scope="col">Gmail / Email</th>
                            <th scope="col">Role</th>
                            <th scope="col">Status</th>
                            <th scope="col">Attempts</th>
                            <th scope="col">Best Score</th>
                            <th scope="col">Average Score</th>
                            <th scope="col">Action</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="u" items="${users}">
                            <tr class="user-row" data-search="<c:out value='${u.email}'/> <c:out value='${u.name}'/>">
                                <td>${u.userId}</td>
                                <td class="user-name"><c:out value="${u.name}"/></td>
                                <td>
                                    <a href="${pageContext.request.contextPath}/admin/users?action=performance&user_id=${u.userId}"
                                       class="user-email">
                                        <c:out value="${u.email}"/>
                                    </a>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${u.role == 'Admin' || u.role == 'admin'}">
                                            <span class="badge role-admin"><c:out value="${u.role}"/></span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge role-user"><c:out value="${u.role}"/></span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${u.active}">
                                            <span class="badge status-active">Active</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge status-deleted">Deleted</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>${u.totalAttempts}</td>
                                <td>
                                    <span class="score-pill">
                                        <fmt:formatNumber value="${u.bestPercentage}" maxFractionDigits="1" minFractionDigits="1"/>%
                                    </span>
                                </td>
                                <td>
                                    <fmt:formatNumber value="${u.averagePercentage}" maxFractionDigits="1" minFractionDigits="1"/>%
                                </td>
                                <td>
                                    <div style="display:flex;gap:8px;flex-wrap:wrap;align-items:center;">
                                        <a href="${pageContext.request.contextPath}/admin/users?action=performance&user_id=${u.userId}"
                                           class="btn btn-primary">
                                            View Performance
                                        </a>
                                        <c:choose>
                                            <c:when test="${u.active}">
                                                <form method="post" action="${pageContext.request.contextPath}/admin/users" style="margin:0;">
                                                    <input type="hidden" name="action" value="deactivate">
                                                    <input type="hidden" name="user_id" value="${u.userId}">
                                                    <input type="hidden" name="search" value="<c:out value='${search}'/>">
                                                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                                    <button type="submit" class="btn btn-danger"
                                                            onclick="return confirm('Mark this user as deleted (deactivated)? Their quiz history stays saved, and they cannot log in until restored.');">
                                                        Delete
                                                    </button>
                                                </form>
                                            </c:when>
                                            <c:otherwise>
                                                <form method="post" action="${pageContext.request.contextPath}/admin/users" style="margin:0;">
                                                    <input type="hidden" name="action" value="activate">
                                                    <input type="hidden" name="user_id" value="${u.userId}">
                                                    <input type="hidden" name="search" value="<c:out value='${search}'/>">
                                                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                                    <button type="submit" class="btn btn-restore"
                                                            onclick="return confirm('Restore this user account so they can log in and take quizzes again?');">
                                                        Restore
                                                    </button>
                                                </form>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:when>
            <c:otherwise>
                <div class="empty">
                    <h3>No Users Found</h3>
                    <p>No registered users matched your search.</p>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<script>
    function filterUsersTable() {
        var input = document.getElementById("userSearchInput");
        if (!input) return;
        var filter = input.value.toLowerCase().trim();
        var rows = document.querySelectorAll("#usersTable .user-row");
        rows.forEach(function (row) {
            var text = (row.getAttribute("data-search") || "").toLowerCase();
            row.style.display = text.indexOf(filter) !== -1 ? "" : "none";
        });
    }
</script>

</body>
</html>
