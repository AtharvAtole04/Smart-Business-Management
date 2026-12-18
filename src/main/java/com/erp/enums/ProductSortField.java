package com.erp.enums;

/**
 * Whitelisted sort fields for Product JPQL queries to prevent query injection.
 */
public enum ProductSortField {

    NAME("productName", "p.productName", "Product Name"),
    SKU("sku", "p.sku", "SKU"),
    PURCHASE_PRICE("purchasePrice", "p.purchasePrice", "Purchase Price"),
    SELLING_PRICE("sellingPrice", "p.sellingPrice", "Selling Price"),
    STOCK_QUANTITY("stockQuantity", "p.stockQuantity", "Stock Quantity"),
    CREATED_AT("createdAt", "p.createdAt", "Creation Date");

    private final String paramValue;
    private final String jpqlPath;
    private final String label;

    ProductSortField(String paramValue, String jpqlPath, String label) {
        this.paramValue = paramValue;
        this.jpqlPath = jpqlPath;
        this.label = label;
    }

    public String getParamValue() {
        return paramValue;
    }

    public String getJpqlPath() {
        return jpqlPath;
    }

    public String getLabel() {
        return label;
    }

    public static ProductSortField fromParam(String value) {
        if (value == null || value.isBlank()) {
            return CREATED_AT;
        }
        String normalized = value.trim();
        for (ProductSortField field : values()) {
            if (field.paramValue.equalsIgnoreCase(normalized)
                    || field.name().equalsIgnoreCase(normalized)) {
                return field;
            }
        }
        return CREATED_AT;
    }
}
