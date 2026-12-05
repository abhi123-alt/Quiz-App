<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Manage Admins | Admin</title>
    <style>
        * { box-sizing: border-box; }
        body { margin: 0; font-family: Arial, sans-serif; background: #f5f7fb; color: #1f2937; }
        .sidebar {
            position: fixed; left: 0; top: 0; width: 240px; height: 100vh;
            background: #111827; padding: 25px 15px; color: white; overflow-y: auto;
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
            margin-bottom: 25px; flex-wrap: wrap; gap: 15px;
        }
        .topbar h1 { margin: 0 0 6px; font-size: 28px; }
        .topbar p { margin: 0; color: #6b7280; }
        .admin-name {
            background: white; padding: 10px 15px; border-radius: 8px;
            box-shadow: 0 3px 12px rgba(0,0,0,0.05); font-size: 14px;
        }
        .card {
            background: white; border-radius: 12px; padding: 25px;
            box-shadow: 0 4px 20px rgba(0,0,0,0.06); margin-bottom: 24px;
        }
        .grid-2 { display: grid; grid-template-columns: repeat(2, 1fr); gap: 15px; }
        .field { display: flex; flex-direction: column; gap: 6px; }
        .field label { font-size: 13px; font-weight: bold; color: #374151; }
        .field input[type="text"],
        .field input[type="email"],
        .field input[type="password"] {
            padding: 11px 13px; border: 1px solid #d1d5db; border-radius: 8px; font-size: 14px;
        }
        .perms-row { display: flex; gap: 20px; flex-wrap: wrap; margin: 16px 0; }
        .perm-check { display: flex; align-items: center; gap: 8px; font-size: 14px; cursor: pointer; }
        .btn {
            padding: 10px 16px; border: none; border-radius: 8px; cursor: pointer;
            font-size: 13px; font-weight: bold; text-decoration: none; display: inline-block;
        }
        .btn-primary { background: #4f46e5; color: white; }
        .btn-primary:hover { background: #4338ca; }
        .btn-save { background: #ecfdf5; color: #047857; }
        .btn-warn { background: #eef2ff; color: #4338ca; }
        .btn-danger { background: #fee2e2; color: #dc2626; }
        .alert-success {
            background: #ecfdf5; color: #065f46; border: 1px solid #a7f3d0;
            padding: 16px; border-radius: 8px; margin-bottom: 18px;
        }
        .alert-error {
            background: #fee2e2; color: #991b1b; border: 1px solid #fecaca;
            padding: 16px; border-radius: 8px; margin-bottom: 18px;
        }
        .cred-box {
            margin-top: 10px; background: white; border: 1px solid #a7f3d0;
            border-radius: 8px; padding: 12px; font-family: monospace; font-size: 13px;
        }
        .table-wrapper { width: 100%; overflow-x: auto; }
        table { width: 100%; border-collapse: collapse; }
        th {
            text-align: left; padding: 12px; background: #f9fafb; color: #6b7280;
            font-size: 12px; text-transform: uppercase; border-bottom: 1px solid #e5e7eb;
        }
        td { padding: 14px 12px; border-bottom: 1px solid #e5e7eb; font-size: 14px; vertical-align: middle; }
        .badge { display: inline-block; padding: 4px 10px; border-radius: 20px; font-size: 12px; font-weight: bold; }
        .badge-super { background: #eef2ff; color: #4338ca; }
        .badge-semi { background: #fef3c7; color: #92400e; }
        .badge-active { background: #dcfce7; color: #166534; }
        .badge-revoked { background: #fee2e2; color: #991b1b; }
        .inline-input { padding: 7px 9px; border: 1px solid #d1d5db; border-radius: 6px; font-size: 13px; width: 130px; }
        .actions-stack { display: flex; flex-direction: column; gap: 8px; }
        @media (max-width: 800px) {
            .grid-2 { grid-template-columns: 1fr; }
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
    <a href="${pageContext.request.contextPath}/admin/quizzes?action=list" class="nav-link">Manage Quizzes</a>
    <a href="${pageContext.request.contextPath}/admin/quizzes?action=add" class="nav-link">Create Quiz</a>
    <a href="${pageContext.request.contextPath}/admin/users" class="nav-link">Users</a>
    <a href="${pageContext.request.contextPath}/admin/quiz-results" class="nav-link">Quiz Max Results</a>
    <a href="${pageContext.request.contextPath}/admin/admins" class="nav-link active">Manage Admins</a>
    <div class="nav-title" style="margin-top:25px;">Account</div>
    <a href="${pageContext.request.contextPath}/logout" class="nav-link">Logout</a>
</div>

<div class="main">
    <div class="topbar">
        <div>
            <h1>Manage Admins</h1>
            <p>Create Semi-Admins with permanent login credentials and grant or revoke their permissions.</p>
        </div>
        <div class="admin-name">${user.name} &bull; ${user.roleDisplayName}</div>
    </div>

    <c:if test="${not empty error}">
        <div class="alert-error"><c:out value="${error}"/></div>
    </c:if>

    <c:if test="${not empty success}">
        <div class="alert-success">
            <div><strong><c:out value="${success}"/></strong></div>
            <c:if test="${not empty createdAdminEmail}">
                <div class="cred-box" id="credText">
                    Email: <span id="credEmail"><c:out value="${createdAdminEmail}"/></span><br>
                    Password: <span id="credPassword"><c:out value="${createdAdminPassword}"/></span><br>
                    Scope: <c:out value="${createdAdminDepartment}"/><br>
                    Login URL: ${pageContext.request.contextPath}/admin/login
                </div>
                <div style="margin-top:10px;display:flex;gap:10px;flex-wrap:wrap;">
                    <button type="button" class="btn btn-warn" onclick="copyCreatedPassword()">Copy Password Only</button>
                    <button type="button" class="btn btn-warn" onclick="copyCredentials()">Copy All Credentials</button>
                    <a class="btn btn-primary"
                       href="mailto:${createdAdminEmail}?subject=Your%20StudyTrack%20Admin%20Credentials&body=Email:%20${createdAdminEmail}%0APassword:%20${createdAdminPassword}%0AScope:%20${createdAdminDepartment}">
                        Open Email Draft
                    </a>
                </div>
            </c:if>
        </div>
    </c:if>

    <div class="card">
        <h3 style="margin-top:0;">Create New Semi-Admin</h3>
        <form method="post" action="${pageContext.request.contextPath}/admin/admins" autocomplete="off">
            <input type="hidden" name="action" value="create">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
            <div class="grid-2">
                <div class="field">
                    <label for="name">Full Name</label>
                    <input type="text" id="name" name="name" placeholder="e.g. Alex Johnson" autocomplete="off" required>
                </div>
                <div class="field">
                    <label for="email">Login Email</label>
                    <input type="email" id="email" name="email" placeholder="semiadmin@example.com" autocomplete="off" required>
                </div>
                <div class="field">
                    <label for="password">Assigned Password (6-72 chars)</label>
                    <div style="display:flex;gap:6px;align-items:center;">
                        <input type="password" id="password" name="password" placeholder="Create login password" minlength="6" maxlength="72" autocomplete="new-password" style="flex:1;" required>
                        <button type="button" class="btn btn-warn" onclick="toggleInputVisibility('password', this)" aria-label="Show password">Show</button>
                    </div>
                </div>
                <div class="field">
                    <label for="department">Assigned Scope (Optional)</label>
                    <input type="text" id="department" name="department" placeholder="e.g. Java &amp; Web Quizzes" autocomplete="off">
                </div>
            </div>
            <div class="perms-row">
                <label class="perm-check">
                    <input type="checkbox" name="canManageQuizzes" checked>
                    Can Create/Edit/Delete Quizzes &amp; Questions
                </label>
                <label class="perm-check">
                    <input type="checkbox" name="canViewResults" checked>
                    Can View Users &amp; Quiz Results
                </label>
            </div>
            <button type="submit" class="btn btn-primary">Create Semi-Admin Account</button>
        </form>
    </div>

    <div class="card">
        <h3 style="margin-top:0;">Administrators &amp; Permissions</h3>
        <div class="table-wrapper">
            <table>
                <thead>
                <tr>
                    <th>ID</th>
                    <th>Admin</th>
                    <th>Role</th>
                    <th>Scope</th>
                    <th>Status</th>
                    <th>Permissions</th>
                    <th>Actions</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="adm" items="${admins}">
                    <tr>
                        <td>${adm.userId}</td>
                        <td>
                            <strong><c:out value="${adm.name}"/></strong><br>
                            <span style="color:#4f46e5;font-size:13px;"><c:out value="${adm.email}"/></span>
                        </td>
                        <td>
                            <c:choose>
                                <c:when test="${adm.superAdmin}">
                                    <span class="badge badge-super">Super Admin</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="badge badge-semi">Semi Admin</span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td>
                            <c:choose>
                                <c:when test="${adm.superAdmin}">
                                    All
                                </c:when>
                                <c:otherwise>
                                    <c:out value="${not empty adm.department ? adm.department : 'General'}"/>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td>
                            <c:choose>
                                <c:when test="${adm.active}">
                                    <span class="badge badge-active">Active</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="badge badge-revoked">Revoked</span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td>
                            <c:choose>
                                <c:when test="${adm.superAdmin}">
                                    Full System Authority (Cannot be restricted)
                                </c:when>
                                <c:otherwise>
                                    <form method="post" action="${pageContext.request.contextPath}/admin/admins" style="display:flex;flex-direction:column;gap:6px;">
                                        <input type="hidden" name="action" value="update_permissions">
                                        <input type="hidden" name="admin_id" value="${adm.userId}">
                                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                        <input type="text" name="department" class="inline-input"
                                               value="<c:out value='${adm.department}'/>" placeholder="Scope">
                                        <label class="perm-check" style="font-size:12px;">
                                            <input type="checkbox" name="isActive" ${adm.active ? 'checked' : ''}> Active Login
                                        </label>
                                        <label class="perm-check" style="font-size:12px;">
                                            <input type="checkbox" name="canManageQuizzes" ${adm.canManageQuizzes ? 'checked' : ''}> Manage Quizzes
                                        </label>
                                        <label class="perm-check" style="font-size:12px;">
                                            <input type="checkbox" name="canViewResults" ${adm.canViewResults ? 'checked' : ''}> View Results
                                        </label>
                                        <button type="submit" class="btn btn-save">Save Permissions</button>
                                    </form>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td>
                            <c:if test="${not adm.superAdmin}">
                                <div class="actions-stack">
                                    <form method="post" action="${pageContext.request.contextPath}/admin/admins" autocomplete="off" style="display:flex;gap:6px;align-items:center;">
                                        <input type="hidden" name="action" value="reset_password">
                                        <input type="hidden" name="admin_id" value="${adm.userId}">
                                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                        <input type="password" id="reset_pwd_${adm.userId}" name="new_password" class="inline-input" placeholder="New password" minlength="6" maxlength="72" autocomplete="new-password" required>
                                        <button type="button" class="btn btn-warn" onclick="toggleInputVisibility('reset_pwd_${adm.userId}', this)">Show</button>
                                        <button type="submit" class="btn btn-warn">Reset</button>
                                    </form>
                                    <form method="post" action="${pageContext.request.contextPath}/admin/admins">
                                        <input type="hidden" name="action" value="demote">
                                        <input type="hidden" name="admin_id" value="${adm.userId}">
                                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                        <button type="submit" class="btn btn-danger"
                                                onclick="return confirm('Revoke admin role and demote to standard User?');">
                                            Revoke Admin Role
                                        </button>
                                    </form>
                                </div>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
</div>

<script>
function copyCredentials() {
    var el = document.getElementById("credText");
    if (el) {
        navigator.clipboard.writeText(el.innerText);
    }
}

function copyCreatedPassword() {
    var el = document.getElementById("credPassword");
    if (el) {
        navigator.clipboard.writeText(el.textContent);
    }
}

function toggleInputVisibility(inputId, btn) {
    var input = document.getElementById(inputId);
    if (!input) {
        return;
    }
    if (input.type === "password") {
        input.type = "text";
        if (btn) { btn.textContent = "Hide"; }
    } else {
        input.type = "password";
        if (btn) { btn.textContent = "Show"; }
    }
}
</script>
</body>
</html>
