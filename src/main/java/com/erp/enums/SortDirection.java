package com.erp.enums;

public enum SortDirection {

    ASC("Ascending"),
    DESC("Descending");

    private final String label;

    SortDirection(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static SortDirection fromParam(String value) {
        if (value != null && "ASC".equalsIgnoreCase(value.trim())) {
            return ASC;
        }
        return DESC;
    }
}
