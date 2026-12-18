<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Product Details | ERP</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">
</head>

<body class="bg-light">
<%@ include file="/WEB-INF/views/auth/session.jspf" %>

<div class="container py-4">

    <div class="d-flex justify-content-between align-items-center mb-4">
        <div>
            <h2 class="mb-0">Product Details</h2>
            <small class="text-muted">Complete product catalog and inventory metadata</small>
        </div>
        <div class="d-flex gap-2">
            <c:if test="${canManage}">
                <a href="${pageContext.request.contextPath}/products/edit?id=${product.productId}"
               class="btn btn-warning">
                Edit Product
            </a>
            </c:if>
            <a href="${pageContext.request.contextPath}/products"
               class="btn btn-secondary">
                Back to Products
            </a>
        </div>
    </div>

    <div class="card shadow-sm">
        <div class="card-header bg-dark text-white d-flex justify-content-between align-items-center">
            <div>
                <h5 class="mb-0"><c:out value="${product.productName}"/></h5>
                <small class="text-light">SKU: <c:out value="${product.sku}"/></small>
            </div>
            <div>
                <c:choose>
                    <c:when test="${product.status}">
                        <span class="badge bg-success fs-6">Active</span>
                    </c:when>
                    <c:otherwise>
                        <span class="badge bg-secondary fs-6">Inactive</span>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>

        <div class="card-body">
            <div class="row g-4">
                <div class="col-md-6">
                    <table class="table table-bordered mb-0">
                        <tbody>
                            <tr>
                                <th class="bg-light" style="width: 40%;">Product ID</th>
                                <td>${product.productId}</td>
                            </tr>
                            <tr>
                                <th class="bg-light">Product Name</th>
                                <td><c:out value="${product.productName}"/></td>
                            </tr>
                            <tr>
                                <th class="bg-light">SKU</th>
                                <td><code><c:out value="${product.sku}"/></code></td>
                            </tr>
                            <tr>
                                <th class="bg-light">Category</th>
                                <td>
                                    <c:out value="${product.category.categoryName}"/>
                                    <c:choose>
                                        <c:when test="${product.category.status}">
                                            <span class="badge bg-success ms-1">Active</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge bg-secondary ms-1">Inactive</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                            </tr>
                            <tr>
                                <th class="bg-light">Unit</th>
                                <td><c:out value="${product.unit}"/></td>
                            </tr>
                            <tr>
                                <th class="bg-light">HSN Code</th>
                                <td>
                                    <c:choose>
                                        <c:when test="${not empty product.hsnCode}">
                                            <c:out value="${product.hsnCode}"/>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="text-muted">N/A</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                            </tr>
                            <tr>
                                <th class="bg-light">GST Rate</th>
                                <td>${product.gstRate}%</td>
                            </tr>
                        </tbody>
                    </table>
                </div>

                <div class="col-md-6">
                    <table class="table table-bordered mb-0">
                        <tbody>
                            <tr>
                                <th class="bg-light" style="width: 40%;">Purchase Price</th>
                                <td>₹<fmt:formatNumber value="${product.purchasePrice}" pattern="#,##0.00"/></td>
                            </tr>
                            <tr>
                                <th class="bg-light">Selling Price</th>
                                <td>₹<fmt:formatNumber value="${product.sellingPrice}" pattern="#,##0.00"/></td>
                            </tr>
                            <tr>
                                <th class="bg-light">Stock Quantity</th>
                                <td>
                                    <c:choose>
                                        <c:when test="${product.stockQuantity <= 0}">
                                            <span class="badge bg-danger">${product.stockQuantity} (Out of Stock)</span>
                                        </c:when>
                                        <c:when test="${product.stockQuantity <= product.minimumStock}">
                                            <span class="badge bg-warning text-dark">${product.stockQuantity} (Low Stock)</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge bg-success">${product.stockQuantity} (In Stock)</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                            </tr>
                            <tr>
                                <th class="bg-light">Minimum Stock</th>
                                <td>${product.minimumStock}</td>
                            </tr>
                            <tr>
                                <th class="bg-light">Status</th>
                                <td>
                                    <c:choose>
                                        <c:when test="${product.status}">
                                            <span class="badge bg-success">Active</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge bg-secondary">Inactive</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                            </tr>
                            <tr>
                                <th class="bg-light">Created Date</th>
                                <td><c:out value="${createdAtFormatted}"/></td>
                            </tr>
                            <tr>
                                <th class="bg-light">Last Updated</th>
                                <td><c:out value="${updatedAtFormatted}"/></td>
                            </tr>
                        </tbody>
                    </table>
                </div>

                <div class="col-12">
                    <div class="border rounded p-3 bg-light">
                        <div class="fw-semibold mb-1">Description</div>
                        <c:choose>
                            <c:when test="${not empty product.description}">
                                <div style="white-space: pre-wrap;"><c:out value="${product.description}"/></div>
                            </c:when>
                            <c:otherwise>
                                <span class="text-muted">No description provided.</span>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </div>
        </div>

        <div class="card-footer bg-white d-flex justify-content-end gap-2">
            <c:if test="${canManage}">
                <a href="${pageContext.request.contextPath}/products/edit?id=${product.productId}"
               class="btn btn-warning">
                Edit
            </a>
            </c:if>
            <a href="${pageContext.request.contextPath}/products"
               class="btn btn-secondary">
                Back
            </a>
        </div>
    </div>

</div>

</body>
</html>
