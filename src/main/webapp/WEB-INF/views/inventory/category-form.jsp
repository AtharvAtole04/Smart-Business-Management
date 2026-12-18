
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>Category Form | ERP</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">
</head>

<body class="bg-light">
<%@ include file="/WEB-INF/views/auth/session.jspf" %>

<div class="container mt-5">

    <div class="row justify-content-center">
        <div class="col-md-6">

            <div class="card shadow-sm">

                <div class="card-header bg-primary text-white">

                    <h4 class="mb-0">
                        ${empty category.categoryId
                            ? 'Add Category'
                            : 'Edit Category'}
                    </h4>

                </div>

                <div class="card-body">

                    <c:if test="${not empty error}">
                        <div class="alert alert-danger">
                            <c:out value="${error}"/>
                        </div>
                    </c:if>

                    <form:form
                        action="${pageContext.request.contextPath}/categories/save"
                        method="post"
                        modelAttribute="category">

                        <form:hidden path="categoryId"/>

                        <div class="mb-3">

                            <label class="form-label">
                                Category Name
                            </label>

                            <form:input
                                path="categoryName"
                                cssClass="form-control"
                                maxlength="100"
                                required="required"/>

                            <form:errors
                                path="categoryName"
                                cssClass="text-danger"/>

                        </div>

                        <div class="mb-3">

                            <label class="form-label">
                                Description
                            </label>

                            <form:textarea
                                path="description"
                                cssClass="form-control"
                                rows="4"/>

                        </div>

                        <button type="submit"
                                class="btn btn-primary">
                            Save Category
                        </button>

                        <a href="${pageContext.request.contextPath}/categories"
                           class="btn btn-secondary">
                            Cancel
                        </a>

                    </form:form>

                </div>
            </div>
        </div>
    </div>
</div>

</body>
</html>
