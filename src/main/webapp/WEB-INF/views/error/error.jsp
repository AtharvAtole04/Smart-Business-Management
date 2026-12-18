<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Error | Smart Business Management</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">
</head>
<body class="bg-light">

<div class="container py-5">
    <div class="row justify-content-center">
        <div class="col-md-7">
            <div class="card shadow-sm border-danger">
                <div class="card-header bg-danger text-white">
                    <h4 class="mb-0">
                        <c:out value="${empty errorTitle ? 'Request Error' : errorTitle}"/>
                    </h4>
                </div>
                <div class="card-body">
                    <p class="mb-4">
                        <c:out value="${empty errorMessage ? 'Unable to complete the requested operation.' : errorMessage}"/>
                    </p>
                    <a href="${empty backUrl ? pageContext.request.contextPath.concat('/products') : backUrl}"
                       class="btn btn-primary">
                        Go Back
                    </a>
                </div>
            </div>
        </div>
    </div>
</div>

</body>
</html>
