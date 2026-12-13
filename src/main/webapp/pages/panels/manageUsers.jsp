<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Manage Users - Admin Panel</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/global.css" rel="stylesheet">
    <style>
        .inactive-row {
            opacity: 0.5;
            background-color: #f8f9fa !important;
        }
        .stat-card {
            border-radius: 10px;
            border: none;
        }
    </style>
</head>
<body>

<div class="container-fluid">
    <div class="row">
        <jsp:include page="/pages/blocks/header.jsp"/>
        <jsp:include page="/pages/blocks/adminSidebar.jsp"/>

        <div class="col-md-10">
            <div class="container mt-4">
                <h2><i class="fa-solid fa-users"></i> Manage Users</h2>
                <hr>

                <c:set var="totalCount" value="0"/>
                <c:set var="activeCount" value="0"/>
                <c:set var="inactiveCount" value="0"/>

                <c:forEach var="user" items="${allUsers}">
                    <c:if test="${not empty user.studentId or not empty user.companyId}">
                        <c:set var="totalCount" value="${totalCount + 1}"/>
                        <c:choose>
                            <c:when test="${user.isActive}">
                                <c:set var="activeCount" value="${activeCount + 1}"/>
                            </c:when>
                            <c:otherwise>
                                <c:set var="inactiveCount" value="${inactiveCount + 1}"/>
                            </c:otherwise>
                        </c:choose>
                    </c:if>
                </c:forEach>

                <div class="row mb-4 text-center">
                    <div class="col-md-4">
                        <div class="card stat-card bg-primary text-white shadow-sm">
                            <div class="card-body">
                                <h5 class="card-title"><i class="fa-solid fa-users"></i> Total Conturi</h5>
                                <h2 class="mb-0">${totalCount}</h2>
                            </div>
                        </div>
                    </div>
                    <div class="col-md-4">
                        <div class="card stat-card bg-success text-white shadow-sm">
                            <div class="card-body">
                                <h5 class="card-title"><i class="fa-solid fa-check-circle"></i> Active</h5>
                                <h2 class="mb-0">${activeCount}</h2>
                            </div>
                        </div>
                    </div>
                    <div class="col-md-4">
                        <div class="card stat-card bg-danger text-white shadow-sm">
                            <div class="card-body">
                                <h5 class="card-title"><i class="fa-solid fa-times-circle"></i> Dezactivate</h5>
                                <h2 class="mb-0">${inactiveCount}</h2>
                            </div>
                        </div>
                    </div>
                </div>

                <c:if test="${not empty sessionScope.success}">
                    <div class="alert alert-success alert-dismissible fade show" role="alert">
                        <i class="fa-solid fa-check-circle"></i> ${sessionScope.success}
                        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                    </div>
                    <c:remove var="success" scope="session"/>
                </c:if>

                <c:if test="${not empty sessionScope.error}">
                    <div class="alert alert-danger alert-dismissible fade show" role="alert">
                        <i class="fa-solid fa-exclamation-circle"></i> ${sessionScope.error}
                        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                    </div>
                    <c:remove var="error" scope="session"/>
                </c:if>

                <div class="d-flex justify-content-between align-items-center mb-3">
                    <h4 class="mb-0">Listă Utilizatori</h4>
                    <div class="d-flex align-items-center">
                        <label for="statusFilter" class="me-2 fw-bold text-muted"><i class="fa-solid fa-filter"></i> Filtru:</label>
                        <select id="statusFilter" class="form-select shadow-sm" style="width: auto;" onchange="filterTable()">
                            <option value="all">Toate Conturile</option>
                            <option value="active">Doar Active</option>
                            <option value="inactive">Doar Dezactivate</option>
                        </select>
                    </div>
                </div>

                <div class="table-responsive">
                    <table class="table table-striped table-hover border">
                        <thead class="table-dark">
                        <tr>
                            <th>ID</th>
                            <th>Username</th>
                            <th>Email</th>
                            <th>Type</th>
                            <th>Status</th>
                            <th>Actions</th>
                        </tr>
                        </thead>
                        <tbody id="usersTableBody">
                        <c:forEach var="user" items="${allUsers}">

                            <c:if test="${not empty user.studentId or not empty user.companyId}">

                                <tr class="user-row ${user.isActive ? '' : 'inactive-row'}"
                                    data-status="${user.isActive ? 'active' : 'inactive'}">
                                    <td>${user.userId}</td>
                                    <td>${user.username}</td>
                                    <td>${user.email}</td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${not empty user.studentId}">
                                                    <span class="badge bg-info">
                                                        <i class="fa-solid fa-user-graduate"></i> Student
                                                    </span>
                                            </c:when>
                                            <c:when test="${not empty user.companyId}">
                                                    <span class="badge bg-success">
                                                        <i class="fa-solid fa-building"></i> Company
                                                    </span>
                                            </c:when>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${user.isActive}">
                                                    <span class="badge bg-success">
                                                        <i class="fa-solid fa-check-circle"></i> Active
                                                    </span>
                                            </c:when>
                                            <c:otherwise>
                                                    <span class="badge bg-danger">
                                                        <i class="fa-solid fa-times-circle"></i> Inactive
                                                    </span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <a href="${pageContext.request.contextPath}/EditUser?id=${user.userId}"
                                           class="btn btn-sm btn-warning">
                                            <i class="fa-solid fa-edit"></i> Edit
                                        </a>

                                        <c:choose>
                                            <c:when test="${user.isActive}">
                                                <a href="${pageContext.request.contextPath}/ToggleUserStatus?id=${user.userId}"
                                                   class="btn btn-sm btn-danger"
                                                   onclick="return confirm('Dezactivezi acest user?')">
                                                    <i class="fa-solid fa-ban"></i> Deactivate
                                                </a>
                                            </c:when>
                                            <c:otherwise>
                                                <a href="${pageContext.request.contextPath}/ToggleUserStatus?id=${user.userId}"
                                                   class="btn btn-sm btn-success"
                                                   onclick="return confirm('Activezi acest user?')">
                                                    <i class="fa-solid fa-check"></i> Activate
                                                </a>
                                            </c:otherwise>
                                        </c:choose>

                                        <a href="${pageContext.request.contextPath}/DeleteUser?id=${user.userId}"
                                           class="btn btn-sm btn-outline-danger"
                                           onclick="return confirm('ATENȚIE: Ștergi PERMANENT acest user din DB?')">
                                            <i class="fa-solid fa-trash"></i> Delete
                                        </a>
                                    </td>
                                </tr>
                            </c:if>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>

                <c:if test="${empty allUsers}">
                    <div class="alert alert-info" role="alert">
                        <i class="fa-solid fa-info-circle"></i> Nu exista utilizatori în sistem.
                    </div>
                </c:if>
            </div>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>

<script>
    function filterTable() {
        const filterValue = document.getElementById('statusFilter').value;
        const rows = document.querySelectorAll('.user-row');

        rows.forEach(row => {
            const status = row.getAttribute('data-status');

            if (filterValue === 'all') {
                row.style.display = '';
            } else if (filterValue === status) {
                row.style.display = '';
            } else {
                row.style.display = 'none';
            }
        });
    }
</script>
</body>
</html>