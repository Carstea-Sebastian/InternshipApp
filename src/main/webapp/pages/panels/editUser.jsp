<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Edit User - Admin Panel</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/global.css" rel="stylesheet">
</head>
<body>

<div class="container-fluid">
    <div class="row">
        <!--header-->
        <jsp:include page="/pages/blocks/header.jsp"/>
        <!--sidebar-->
        <jsp:include page="/pages/blocks/adminSidebar.jsp"/>

        <!-- Main Content -->
        <div class="col-md-10">
            <div class="container mt-4">
                <h2><i class="fa-solid fa-user-edit"></i> Edit User</h2>
                <hr>

                <div class="card">
                    <div class="card-body">
                        <form method="post" action="${pageContext.request.contextPath}/EditUser">
                            <input type="hidden" name="userId" value="${user.userId}">

                            <div class="mb-3">
                                <label for="username" class="form-label">Username</label>
                                <input type="text" class="form-control" id="username"
                                       name="username" value="${user.username}" required>
                            </div>

                            <div class="mb-3">
                                <label for="email" class="form-label">Email</label>
                                <input type="email" class="form-control" id="email"
                                       name="email" value="${user.email}" required>
                            </div>

                            <div class="mb-3">
                                <label for="password" class="form-label">
                                    New Password <small class="text-muted">(lasă gol pentru a nu schimba)</small>
                                </label>
                                <input type="password" class="form-control" id="password"
                                       name="password" placeholder="Introdu parolă nouă (opțional)">
                            </div>

                            <c:if test="${not empty user.studentId}">
                                <div class="alert alert-info">
                                    <strong>Student:</strong> ${user.studentName}
                                </div>
                            </c:if>

                            <c:if test="${not empty user.companyId}">
                                <div class="alert alert-success">
                                    <strong>Company:</strong> ${user.companyName}
                                </div>
                            </c:if>

                            <div class="d-flex gap-2">
                                <button type="submit" class="btn btn-primary">
                                    <i class="fa-solid fa-save"></i> Save Changes
                                </button>
                                <a href="${pageContext.request.contextPath}/ManageUsers"
                                   class="btn btn-secondary">
                                    <i class="fa-solid fa-times"></i> Cancel
                                </a>
                            </div>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>

</body>
</html>