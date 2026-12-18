<%@ page contentType="text/html;charset=UTF-8" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Smart Business Management</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">
</head>
<body class="bg-light">
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/auth/session.jspf" %>

<div class="container mt-5">
    <div class="card shadow-sm">
        <div class="card-body p-4">
            <h1 class="mb-2">Smart Business Management System</h1>
            <p class="text-muted mb-4">Choose an inventory section.</p>

            <div class="d-flex gap-2">
                <a href="${pageContext.request.contextPath}/products"
                   class="btn btn-primary">
                    Go to Products
                </a>
                <a href="${pageContext.request.contextPath}/categories"
                   class="btn btn-outline-secondary">
                    Categories
                </a>
            </div>
        </div>
    </div>
</div>

</body>
</html>