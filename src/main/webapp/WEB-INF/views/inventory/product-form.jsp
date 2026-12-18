
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>Product Form | ERP</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">
</head>

<body class="bg-light">
<%@ include file="/WEB-INF/views/auth/session.jspf" %>

<div class="container mt-4 mb-5">

    <div class="card shadow-sm">

        <div class="card-header bg-primary text-white">

            <h4 class="mb-0">
                ${empty product.productId
                    ? 'Add Product'
                    : 'Edit Product'}
            </h4>

        </div>

        <div class="card-body">

            <!-- Error message -->

            <c:if test="${not empty error}">

                <div class="alert alert-danger">
                    <c:out value="${error}"/>
                </div>

            </c:if>

            <c:if test="${empty categories}">

                <div class="alert alert-warning">
                    No active categories available.

                    <c:if test="${canManage}">
                        <a href="${pageContext.request.contextPath}/categories/add">
                        Create a category first.
                    </a>
                    </c:if>
                </div>

            </c:if>

            <form:form
                action="${pageContext.request.contextPath}/products/save"
                method="post"
                modelAttribute="product">

                <form:hidden path="productId"/>

                <form:errors path="*" cssClass="text-danger"/>

                <div class="row">

                    <!-- Product name -->

                    <div class="col-md-6 mb-3">

                        <label class="form-label">
                            Product Name *
                        </label>

                        <form:input
                            path="productName"
                            cssClass="form-control"
                            maxlength="150"
                            required="required"/>

                        <form:errors path="productName"
                                     cssClass="text-danger"/>

                    </div>

                    <!-- SKU -->

                    <div class="col-md-6 mb-3">

                        <label class="form-label">
                            SKU *
                        </label>

                        <form:input
                            path="sku"
                            cssClass="form-control"
                            maxlength="50"
                            required="required"/>

                        <form:errors path="sku"
                                     cssClass="text-danger"/>

                    </div>

                    <!-- Category -->

                    <div class="col-md-6 mb-3">

                        <label class="form-label">
                            Category *
                        </label>

                        <form:select
                            path="category.categoryId"
                            cssClass="form-select"
                            required="required">

                            <form:option value=""
                                         label="Select Category"/>

                            <form:options
                                items="${categories}"
                                itemValue="categoryId"
                                itemLabel="categoryName"/>

                        </form:select>

                        <form:errors path="category.categoryId"
                                     cssClass="text-danger"/>

                    </div>

                    <!-- Unit -->

                    <div class="col-md-6 mb-3">

                        <label class="form-label">
                            Unit *
                        </label>

                        <form:select
                            path="unit"
                            cssClass="form-select"
                            required="required">

                            <form:option value=""
                                         label="Select Unit"/>

                            <form:option value="Piece" label="Piece"/>
                            <form:option value="Kg" label="Kilogram"/>
                            <form:option value="Gram" label="Gram"/>
                            <form:option value="Litre" label="Litre"/>
                            <form:option value="ML" label="Millilitre"/>
                            <form:option value="Box" label="Box"/>
                            <form:option value="Packet" label="Packet"/>
                            <form:option value="Bag" label="Bag"/>
                            <form:option value="Bottle" label="Bottle"/>
                            <form:option value="Dozen" label="Dozen"/>

                        </form:select>

                    </div>

                    <!-- Purchase price -->

                    <div class="col-md-6 mb-3">

                        <label class="form-label">
                            Purchase Price (₹) *
                        </label>

                        <form:input
                            path="purchasePrice"
                            type="number"
                            min="0"
                            step="0.01"
                            cssClass="form-control"
                            required="required"/>

                        <form:errors path="purchasePrice"
                                     cssClass="text-danger"/>

                    </div>

                    <!-- Selling price -->

                    <div class="col-md-6 mb-3">

                        <label class="form-label">
                            Selling Price (₹) *
                        </label>

                        <form:input
                            path="sellingPrice"
                            type="number"
                            min="0"
                            step="0.01"
                            cssClass="form-control"
                            required="required"/>

                        <form:errors path="sellingPrice"
                                     cssClass="text-danger"/>

                    </div>

                    <!-- Minimum stock -->

                    <div class="col-md-6 mb-3">

                        <label class="form-label">
                            Minimum Stock *
                        </label>

                        <form:input
                            path="minimumStock"
                            type="number"
                            min="0"
                            step="0.001"
                            cssClass="form-control"
                            required="required"/>

                        <form:errors path="minimumStock"
                                     cssClass="text-danger"/>

                        <small class="text-muted">
                            Low stock warning threshold.
                        </small>

                    </div>

                    <!-- GST rate -->

                    <div class="col-md-6 mb-3">

                        <label class="form-label">
                            GST Rate (%) *
                        </label>

                        <form:input
                            path="gstRate"
                            type="number"
                            min="0"
                            max="100"
                            step="0.01"
                            cssClass="form-control"
                            required="required"/>

                        <form:errors path="gstRate"
                                     cssClass="text-danger"/>

                    </div>

                    <!-- HSN code -->

                    <div class="col-md-6 mb-3">

                        <label class="form-label">
                            HSN Code
                        </label>

                        <form:input
                            path="hsnCode"
                            maxlength="20"
                            cssClass="form-control"/>

                    </div>

                    <!-- Current stock: display only -->

                    <c:if test="${not empty product.productId}">

                        <div class="col-md-6 mb-3">

                            <label class="form-label">
                                Current Stock
                            </label>

                            <input type="text"
                                   value="${product.stockQuantity}"
                                   class="form-control"
                                   readonly>

                            <small class="text-muted">
                                Stock is managed through inventory transactions.
                            </small>

                        </div>

                    </c:if>

                    <!-- Description -->

                    <div class="col-md-12 mb-3">

                        <label class="form-label">
                            Description
                        </label>

                        <form:textarea
                            path="description"
                            rows="4"
                            cssClass="form-control"/>

                    </div>

                </div>

                <!-- Buttons -->

                <button type="submit"
                        class="btn btn-primary">
                    Save Product
                </button>

                <a href="${pageContext.request.contextPath}/products"
                   class="btn btn-secondary">
                    Cancel
                </a>

            </form:form>

        </div>

    </div>

</div>

</body>
</html>
