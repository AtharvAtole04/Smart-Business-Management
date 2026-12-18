<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Product Management | ERP</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">
</head>

<body class="bg-light">
<%@ include file="/WEB-INF/views/auth/session.jspf" %>

<div class="container-fluid px-4 py-4">

    <%-- Page Header --%>
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-4">
        <div>
            <h2 class="mb-0">
                <c:out value="${empty pageTitle ? 'Product Management' : pageTitle}"/>
            </h2>
            <small class="text-muted">Inventory catalog, stock thresholds, and pricing</small>
        </div>
        <div class="d-flex flex-wrap gap-2">
            <a href="${pageContext.request.contextPath}/"
               class="btn btn-outline-secondary">
                Home
            </a>
            <a href="${pageContext.request.contextPath}/categories"
               class="btn btn-outline-primary">
                Categories
            </a>
            <c:if test="${canManage}">
                <a href="${pageContext.request.contextPath}/products/add"
               class="btn btn-primary">
                + Add Product
            </a>
            </c:if>
        </div>
    </div>

    <%-- Flash & Status Alerts --%>
    <c:if test="${not empty success}">
        <div class="alert alert-success alert-dismissible fade show" role="alert">
            <c:out value="${success}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
        </div>
    </c:if>

    <c:if test="${not empty warning}">
        <div class="alert alert-warning alert-dismissible fade show" role="alert">
            <c:out value="${warning}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
        </div>
    </c:if>

    <c:if test="${not empty error}">
        <div class="alert alert-danger alert-dismissible fade show" role="alert">
            <c:out value="${error}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
        </div>
    </c:if>

    <%-- Inventory Summary Cards --%>
    <c:if test="${not empty summary}">
        <div class="row row-cols-2 row-cols-md-3 row-cols-xl-6 g-3 mb-4">
            <div class="col">
                <div class="card shadow-sm h-100 border-start border-4 border-primary">
                    <div class="card-body py-3">
                        <div class="text-muted small">Total Products</div>
                        <div class="fs-4 fw-bold">${summary.totalProducts}</div>
                    </div>
                </div>
            </div>
            <div class="col">
                <div class="card shadow-sm h-100 border-start border-4 border-success">
                    <div class="card-body py-3">
                        <div class="text-muted small">Active Products</div>
                        <div class="fs-4 fw-bold text-success">${summary.activeProducts}</div>
                    </div>
                </div>
            </div>
            <div class="col">
                <div class="card shadow-sm h-100 border-start border-4 border-secondary">
                    <div class="card-body py-3">
                        <div class="text-muted small">Inactive Products</div>
                        <div class="fs-4 fw-bold text-secondary">${summary.inactiveProducts}</div>
                    </div>
                </div>
            </div>
            <div class="col">
                <div class="card shadow-sm h-100 border-start border-4 border-warning">
                    <div class="card-body py-3">
                        <div class="text-muted small">Low-Stock Active</div>
                        <div class="fs-4 fw-bold text-warning">${summary.lowStockActiveProducts}</div>
                    </div>
                </div>
            </div>
            <div class="col">
                <div class="card shadow-sm h-100 border-start border-4 border-danger">
                    <div class="card-body py-3">
                        <div class="text-muted small">Out-of-Stock Active</div>
                        <div class="fs-4 fw-bold text-danger">${summary.outOfStockActiveProducts}</div>
                    </div>
                </div>
            </div>
            <div class="col">
                <div class="card shadow-sm h-100 border-start border-4 border-info">
                    <div class="card-body py-3">
                        <div class="text-muted small">Est. Inventory Value</div>
                        <div class="fs-5 fw-bold text-dark">
                            ₹<fmt:formatNumber value="${summary.estimatedInventoryValue}" pattern="#,##0.00"/>
                        </div>
                        <div class="text-muted" style="font-size: 0.72rem;">
                            Estimate (active stock × purchase price)
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </c:if>

    <%-- Combined Filter, Sort & Page Size Form --%>
    <div class="card shadow-sm mb-4">
        <div class="card-body">
            <form action="${pageContext.request.contextPath}/products" method="get" class="row g-3 align-items-end">
                <input type="hidden" name="page" value="1"/>

                <div class="col-md-3">
                    <label class="form-label small fw-semibold">Search (Name or SKU)</label>
                    <input type="text"
                           name="keyword"
                           value="<c:out value='${filter.keyword}'/>"
                           class="form-control"
                           placeholder="Product name or SKU...">
                </div>

                <div class="col-md-2">
                    <label class="form-label small fw-semibold">Category</label>
                    <select name="categoryId" class="form-select">
                        <option value="">All Categories</option>
                        <c:forEach var="cat" items="${categories}">
                            <option value="${cat.categoryId}"
                                    <c:if test="${filter.categoryId == cat.categoryId}">selected</c:if>>
                                <c:out value="${cat.categoryName}"/>
                                <c:if test="${not cat.status}"> (Inactive)</c:if>
                            </option>
                        </c:forEach>
                    </select>
                </div>

                <div class="col-md-2">
                    <label class="form-label small fw-semibold">Status</label>
                    <select name="status" class="form-select">
                        <option value="" <c:if test="${filter.status == null}">selected</c:if>>All Statuses</option>
                        <option value="true" <c:if test="${filter.status == true}">selected</c:if>>Active</option>
                        <option value="false" <c:if test="${filter.status == false}">selected</c:if>>Inactive</option>
                    </select>
                </div>

                <div class="col-md-2">
                    <label class="form-label small fw-semibold">Stock Level</label>
                    <select name="stockFilter" class="form-select">
                        <c:forEach var="sf" items="${stockFilters}">
                            <option value="${sf}"
                                    <c:if test="${filter.stockFilter == sf}">selected</c:if>>
                                <c:out value="${sf.label}"/>
                            </option>
                        </c:forEach>
                    </select>
                </div>

                <div class="col-md-3">
                    <label class="form-label small fw-semibold">Sort By &amp; Order</label>
                    <div class="input-group">
                        <select name="sortBy" class="form-select">
                            <c:forEach var="sf" items="${sortFields}">
                                <option value="${sf}"
                                        <c:if test="${filter.sortBy == sf}">selected</c:if>>
                                    <c:out value="${sf.label}"/>
                                </option>
                            </c:forEach>
                        </select>
                        <select name="sortDir" class="form-select" style="max-width: 120px;">
                            <c:forEach var="dir" items="${sortDirections}">
                                <option value="${dir}"
                                        <c:if test="${filter.sortDir == dir}">selected</c:if>>
                                    <c:out value="${dir.label}"/>
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                </div>

                <div class="col-md-2">
                    <label class="form-label small fw-semibold">Per Page</label>
                    <select name="size" class="form-select">
                        <c:forEach var="ps" items="${pageSizes}">
                            <option value="${ps}" <c:if test="${filter.size == ps}">selected</c:if>>
                                ${ps} records
                            </option>
                        </c:forEach>
                    </select>
                </div>

                <div class="col-md-10 d-flex flex-wrap gap-2 justify-content-md-end">
                    <button type="submit" class="btn btn-primary">
                        Apply Filters
                    </button>
                    <a href="${pageContext.request.contextPath}/products"
                       class="btn btn-outline-secondary">
                        Reset
                    </a>
                </div>
            </form>
        </div>
    </div>

    <%-- Product Table --%>
    <div class="card shadow-sm">
        <div class="card-body table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-dark">
                    <tr>
                        <th>ID</th>
                        <th>Product Name</th>
                        <th>SKU</th>
                        <th>Category</th>
                        <th>Unit</th>
                        <th>Purchase Price</th>
                        <th>Selling Price</th>
                        <th>Stock</th>
                        <th>Min. Stock</th>
                        <th>GST</th>
                        <th>Status</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="product" items="${products}">
                        <tr>
                            <td>${product.productId}</td>
                            <td class="fw-medium">
                                <c:out value="${product.productName}"/>
                            </td>
                            <td>
                                <code><c:out value="${product.sku}"/></code>
                            </td>
                            <td>
                                <c:out value="${product.category.categoryName}"/>
                                <c:if test="${not product.category.status}">
                                    <span class="badge bg-light text-dark border ms-1">Inactive Cat</span>
                                </c:if>
                            </td>
                            <td>
                                <c:out value="${product.unit}"/>
                            </td>
                            <td>₹<fmt:formatNumber value="${product.purchasePrice}" pattern="#,##0.00"/></td>
                            <td>₹<fmt:formatNumber value="${product.sellingPrice}" pattern="#,##0.00"/></td>
                            <td>
                                <c:choose>
                                    <c:when test="${product.stockQuantity <= 0}">
                                        <span class="badge bg-danger">${product.stockQuantity} (Out)</span>
                                    </c:when>
                                    <c:when test="${product.stockQuantity <= product.minimumStock}">
                                        <span class="badge bg-warning text-dark">${product.stockQuantity} (Low)</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge bg-success">${product.stockQuantity}</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td>${product.minimumStock}</td>
                            <td>${product.gstRate}%</td>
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
                            <td>
                                <div class="d-flex flex-wrap gap-1">
                                    <a href="${pageContext.request.contextPath}/products/view?id=${product.productId}"
                                       class="btn btn-info btn-sm text-white">
                                        View
                                    </a>
                                    <c:if test="${canManage}">
                                        <a href="${pageContext.request.contextPath}/products/edit?id=${product.productId}"
                                       class="btn btn-warning btn-sm">
                                        Edit
                                    </a>
                                    
                                    <c:choose>
                                        <%-- Active Product --%>
                                        <c:when test="${product.status}">
                                            <form action="${pageContext.request.contextPath}/products/deactivate"
                                                  method="post"
                                                  class="d-inline">
                                                <input type="hidden" name="_csrf" value="${_csrf.token}">
                                                <input type="hidden" name="id" value="${product.productId}">
                                                <button type="submit"
                                                        class="btn btn-danger btn-sm"
                                                        onclick="return confirm('Deactivate this product?')">
                                                    Deactivate
                                                </button>
                                            </form>
                                        </c:when>
                                        <%-- Inactive Product --%>
                                        <c:otherwise>
                                            <form action="${pageContext.request.contextPath}/products/restore"
                                                  method="post"
                                                  class="d-inline">
                                                <input type="hidden" name="_csrf" value="${_csrf.token}">
                                                <input type="hidden" name="id" value="${product.productId}">
                                                <button type="submit"
                                                        class="btn btn-success btn-sm"
                                                        onclick="return confirm('Restore this product?')">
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

                    <c:if test="${empty products}">
                        <tr>
                            <td colspan="12" class="text-center text-muted py-4">
                                <div class="mb-2">No products found matching your criteria.</div>
                                <a href="${pageContext.request.contextPath}/products"
                                   class="btn btn-sm btn-outline-secondary me-1">
                                    Clear Filters
                                </a>
                                <c:if test="${canManage}">
                                    <a href="${pageContext.request.contextPath}/products/add"
                                   class="btn btn-sm btn-primary">
                                    + Add Product
                                </a>
                                </c:if>
                            </td>
                        </tr>
                    </c:if>
                </tbody>
            </table>
        </div>

        <%-- Pagination Footer --%>
        <c:if test="${not empty pageResult}">
            <div class="card-footer bg-white d-flex flex-wrap justify-content-between align-items-center gap-2">
                <div class="text-muted small">
                    <c:choose>
                        <c:when test="${pageResult.totalElements == 0}">
                            Showing 0 of 0 products
                        </c:when>
                        <c:otherwise>
                            Showing <strong>${pageResult.startRecord}</strong> to
                            <strong>${pageResult.endRecord}</strong> of
                            <strong>${pageResult.totalElements}</strong> product(s)
                            &bull; Page <strong>${pageResult.page}</strong> of
                            <strong>${pageResult.totalPages}</strong>
                        </c:otherwise>
                    </c:choose>
                </div>

                <c:if test="${pageResult.totalPages > 1}">
                    <nav aria-label="Product pagination">
                        <ul class="pagination pagination-sm mb-0">
                            <%-- Previous Button --%>
                            <c:url var="prevUrl" value="/products">
                                <c:param name="page" value="${pageResult.page - 1}"/>
                                <c:param name="size" value="${filter.size}"/>
                                <c:if test="${not empty filter.keyword}"><c:param name="keyword" value="${filter.keyword}"/></c:if>
                                <c:if test="${filter.categoryId != null}"><c:param name="categoryId" value="${filter.categoryId}"/></c:if>
                                <c:if test="${filter.status != null}"><c:param name="status" value="${filter.status}"/></c:if>
                                <c:param name="stockFilter" value="${filter.stockFilter}"/>
                                <c:param name="sortBy" value="${filter.sortBy}"/>
                                <c:param name="sortDir" value="${filter.sortDir}"/>
                            </c:url>
                            <li class="page-item <c:if test='${not pageResult.hasPrevious}'>disabled</c:if>">
                                <a class="page-link" href="${pageResult.hasPrevious ? prevUrl : '#'}">Previous</a>
                            </li>

                            <%-- Page Numbers --%>
                            <c:forEach begin="1" end="${pageResult.totalPages}" var="p">
                                <c:url var="pageUrl" value="/products">
                                    <c:param name="page" value="${p}"/>
                                    <c:param name="size" value="${filter.size}"/>
                                    <c:if test="${not empty filter.keyword}"><c:param name="keyword" value="${filter.keyword}"/></c:if>
                                    <c:if test="${filter.categoryId != null}"><c:param name="categoryId" value="${filter.categoryId}"/></c:if>
                                    <c:if test="${filter.status != null}"><c:param name="status" value="${filter.status}"/></c:if>
                                    <c:param name="stockFilter" value="${filter.stockFilter}"/>
                                    <c:param name="sortBy" value="${filter.sortBy}"/>
                                    <c:param name="sortDir" value="${filter.sortDir}"/>
                                </c:url>
                                <li class="page-item <c:if test='${p == pageResult.page}'>active</c:if>">
                                    <a class="page-link" href="${pageUrl}">${p}</a>
                                </li>
                            </c:forEach>

                            <%-- Next Button --%>
                            <c:url var="nextUrl" value="/products">
                                <c:param name="page" value="${pageResult.page + 1}"/>
                                <c:param name="size" value="${filter.size}"/>
                                <c:if test="${not empty filter.keyword}"><c:param name="keyword" value="${filter.keyword}"/></c:if>
                                <c:if test="${filter.categoryId != null}"><c:param name="categoryId" value="${filter.categoryId}"/></c:if>
                                <c:if test="${filter.status != null}"><c:param name="status" value="${filter.status}"/></c:if>
                                <c:param name="stockFilter" value="${filter.stockFilter}"/>
                                <c:param name="sortBy" value="${filter.sortBy}"/>
                                <c:param name="sortDir" value="${filter.sortDir}"/>
                            </c:url>
                            <li class="page-item <c:if test='${not pageResult.hasNext}'>disabled</c:if>">
                                <a class="page-link" href="${pageResult.hasNext ? nextUrl : '#'}">Next</a>
                            </li>
                        </ul>
                    </nav>
                </c:if>
            </div>
        </c:if>
    </div>

</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
