package com.erp.dto;

import java.math.BigDecimal;

public class InventorySummaryDTO {

    private long totalProducts;
    private long activeProducts;
    private long inactiveProducts;
    private long lowStockActiveProducts;
    private long outOfStockActiveProducts;
    private BigDecimal estimatedInventoryValue = BigDecimal.ZERO;

    public long getTotalProducts() {
        return totalProducts;
    }

    public void setTotalProducts(long totalProducts) {
        this.totalProducts = totalProducts;
    }

    public long getActiveProducts() {
        return activeProducts;
    }

    public void setActiveProducts(long activeProducts) {
        this.activeProducts = activeProducts;
    }

    public long getInactiveProducts() {
        return inactiveProducts;
    }

    public void setInactiveProducts(long inactiveProducts) {
        this.inactiveProducts = inactiveProducts;
    }

    public long getLowStockActiveProducts() {
        return lowStockActiveProducts;
    }

    public void setLowStockActiveProducts(long lowStockActiveProducts) {
        this.lowStockActiveProducts = lowStockActiveProducts;
    }

    public long getOutOfStockActiveProducts() {
        return outOfStockActiveProducts;
    }

    public void setOutOfStockActiveProducts(long outOfStockActiveProducts) {
        this.outOfStockActiveProducts = outOfStockActiveProducts;
    }

    public BigDecimal getEstimatedInventoryValue() {
        return estimatedInventoryValue;
    }

    public void setEstimatedInventoryValue(BigDecimal estimatedInventoryValue) {
        this.estimatedInventoryValue = estimatedInventoryValue != null
                ? estimatedInventoryValue
                : BigDecimal.ZERO;
    }
}
