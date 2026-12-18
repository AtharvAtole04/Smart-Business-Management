package com.erp.validation;

import java.math.BigDecimal;

import com.erp.entity.Category;
import com.erp.entity.Product;
import com.erp.exception.BusinessValidationException;

public final class InventoryValidator {

    private static final BigDecimal MAX_GST = new BigDecimal("100");

    private InventoryValidator() {
    }

    public static void validateId(Integer id, String label) {
        if (id == null || id <= 0) {
            throw new BusinessValidationException("Invalid " + label + " ID!");
        }
    }

    public static void validateCategory(Category category) {
        if (category == null) {
            throw new BusinessValidationException("Category is required!");
        }

        category.setCategoryName(
                validateRequiredText(category.getCategoryName(), 100, "Category name"));

        if (category.getDescription() != null) {
            String trimmed = category.getDescription().trim();
            category.setDescription(trimmed.isEmpty() ? null : trimmed);
        }
    }

    public static void validateProduct(Product product) {
        if (product == null) {
            throw new BusinessValidationException("Product is required!");
        }

        product.setProductName(
                validateRequiredText(product.getProductName(), 150, "Product name"));

        product.setSku(
                validateRequiredText(product.getSku(), 50, "SKU"));

        product.setUnit(
                validateRequiredText(product.getUnit(), 20, "Unit"));

        validateDecimal(product.getPurchasePrice(), 10, 2, "Purchase price");
        validateDecimal(product.getSellingPrice(), 10, 2, "Selling price");
        validateDecimal(product.getMinimumStock(), 9, 3, "Minimum stock");

        if (product.getGstRate() == null) {
            product.setGstRate(BigDecimal.ZERO);
        } else {
            validateDecimal(product.getGstRate(), 3, 2, "GST rate");
            if (product.getGstRate().compareTo(MAX_GST) > 0) {
                throw new BusinessValidationException("GST rate cannot exceed 100%!");
            }
        }

        if (product.getHsnCode() != null) {
            String trimmedHsn = product.getHsnCode().trim();
            if (trimmedHsn.length() > 20) {
                throw new BusinessValidationException("HSN code cannot exceed 20 characters!");
            }
            product.setHsnCode(trimmedHsn.isEmpty() ? null : trimmedHsn);
        }

        if (product.getDescription() != null) {
            String trimmedDesc = product.getDescription().trim();
            product.setDescription(trimmedDesc.isEmpty() ? null : trimmedDesc);
        }
    }

    public static String validateRequiredText(String value, int maxLength, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new BusinessValidationException(fieldName + " is required!");
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new BusinessValidationException(
                    fieldName + " cannot exceed " + maxLength + " characters!");
        }
        return trimmed;
    }

    public static void validateDecimal(BigDecimal value,
                                       int maxIntegerDigits,
                                       int maxDecimalDigits,
                                       String fieldName) {
        if (value == null || value.signum() < 0) {
            throw new BusinessValidationException(fieldName + " must be non-negative!");
        }

        BigDecimal normalized = value.stripTrailingZeros();
        int scale = Math.max(0, normalized.scale());
        int integerDigits = normalized.precision() - normalized.scale();

        if (scale > maxDecimalDigits || integerDigits > maxIntegerDigits) {
            throw new BusinessValidationException(
                    fieldName + " exceeds allowed numeric precision ("
                            + maxIntegerDigits + " integer, " + maxDecimalDigits + " decimal digits)!");
        }
    }
}
