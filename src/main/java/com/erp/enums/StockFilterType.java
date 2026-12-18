package com.erp.enums;

public enum StockFilterType {

    ALL("All Stock Levels"),
    IN_STOCK("In Stock"),
    LOW_STOCK("Low Stock"),
    OUT_OF_STOCK("Out of Stock");

    private final String label;

    StockFilterType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static StockFilterType fromParam(String value) {
        if (value == null || value.isBlank()) {
            return ALL;
        }
        for (StockFilterType type : values()) {
            if (type.name().equalsIgnoreCase(value.trim())) {
                return type;
            }
        }
        return ALL;
    }
}
