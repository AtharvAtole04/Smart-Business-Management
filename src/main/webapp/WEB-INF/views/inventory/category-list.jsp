<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Category Management | ERP</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">
</head>

<body class="bg-light">
<%@ include file="/WEB-INF/views/auth/session.jspf" %>

<div class="container mt-5">

    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-4">
        <div>
            <h2 class="mb-0">Category Management</h2>
            <small class="text-muted">Organize product catalog categories</small>
        </div>

        <div class="d-flex gap-2">
            <a href="${pageContext.request.contextPath}/"
               class="btn btn-outline-secondary">
                Home
            </a>
            <a href="${pageContext.request.contextPath}/products"
               class="btn btn-outline-primary">
                Products
            </a>
            <c:if test="${canManage}">
                <a href="${pageContext.request.contextPath}/categories/add"
               class="btn btn-primary">
                + Add Category
            </a>
            </c:if>
        </div>
    </div>

    <c:if test="${not empty success}">
        <div class="alert alert-success alert-dismissible fade show" role="alert">
            <c:out value="${success}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
        </div>
    </c:if>

    <c:if test="${not empty error}">
        <div class="alert alert-danger alert-dismissible fade show" role="alert">
            <c:out value="${error}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
        </div>
    </c:if>

    <div class="card shadow-sm">
        <div class="card-body table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-dark">
                    <tr>
                        <th>ID</th>
                        <th>Category Name</th>
                        <th>Description</th>
                        <th>Status</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="category" items="${categories}">
                        <tr>
                            <td>${category.categoryId}</td>
                            <td class="fw-medium">
                                <c:out value="${category.categoryName}"/>
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${not empty category.description}">
                                        <c:out value="${category.description}"/>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="text-muted">-</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${category.status}">
                                        <span class="badge bg-success">Active</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge bg-secondary">Inactive</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <div class="d-flex flex-wrap gap-1">
                                    <c:if test="${canManage}">
                                        <a href="${pageContext.request.contextPath}/categories/edit?id=${category.categoryId}"
                                       class="btn btn-warning btn-sm">
                                        Edit
                                    </a>
                                    

                                    <c:choose>
                                        <%-- Active Category --%>
                                        <c:when test="${category.status}">
                                            <form action="${pageContext.request.contextPath}/categories/deactivate"
                                                  method="post"
                                                  class="d-inline">
                                                <input type="hidden" name="_csrf" value="${_csrf.token}">
                                                <input type="hidden" name="id" value="${category.categoryId}">
                                                <button type="submit"
                                                        class="btn btn-danger btn-sm"
                                                        onclick="return confirm('Deactivate this category? Categories with active products cannot be deactivated.')">
                                                    Deactivate
                                                </button>
                                            </form>
                                        </c:when>
                                        <%-- Inactive Category --%>
                                        <c:otherwise>
                                            <form action="${pageContext.request.contextPath}/categories/restore"
                                                  method="post"
                                                  class="d-inline">
                                                <input type="hidden" name="_csrf" value="${_csrf.token}">
                                                <input type="hidden" name="id" value="${category.categoryId}">
                                                <button type="submit"
                                                        class="btn btn-success btn-sm"
                                                        onclick="return confirm('Restore this category?')">
                                                    Restore
                                                </button>
                                            </form>
                                        </c:otherwise>
                                    </c:choose>
                                    </c:if>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>

                    <c:if test="${empty categories}">
                        <tr>
                            <td colspan="5" class="text-center text-muted py-4">
                                No categories found.
                            </td>
                        </tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>

</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
