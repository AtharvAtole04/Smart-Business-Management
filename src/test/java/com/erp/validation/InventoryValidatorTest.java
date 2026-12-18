package com.erp.validation;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.erp.entity.Category;
import com.erp.entity.Product;
import com.erp.exception.BusinessValidationException;

class InventoryValidatorTest {

    @Test
    void validateIdRejectsZeroOrNegative() {
        assertThrows(BusinessValidationException.class, () -> InventoryValidator.validateId(null, "product"));
        assertThrows(BusinessValidationException.class, () -> InventoryValidator.validateId(0, "product"));
        assertThrows(BusinessValidationException.class, () -> InventoryValidator.validateId(-5, "category"));
        assertDoesNotThrow(() -> InventoryValidator.validateId(1, "product"));
    }

    @Test
    void validateCategoryTrimsNameAndRejectsBlank() {
        Category valid = new Category("  Electronics  ", "  Devices  ");
        InventoryValidator.validateCategory(valid);
        assertEquals("Electronics", valid.getCategoryName());
        assertEquals("Devices", valid.getDescription());

        Category blank = new Category("   ", null);
        assertThrows(BusinessValidationException.class, () -> InventoryValidator.validateCategory(blank));
    }

    @Test
    void validateProductEnforcesPrecisionGstAndRequiredFields() {
        Product p = createValidProduct();
        assertDoesNotThrow(() -> InventoryValidator.validateProduct(p));

        p.setPurchasePrice(new BigDecimal("-1.00"));
        assertThrows(BusinessValidationException.class, () -> InventoryValidator.validateProduct(p));

        p.setPurchasePrice(new BigDecimal("10.00"));
        p.setGstRate(new BigDecimal("105.00"));
        assertThrows(BusinessValidationException.class, () -> InventoryValidator.validateProduct(p));

        p.setGstRate(new BigDecimal("18.00"));
        p.setMinimumStock(new BigDecimal("1.1234"));
        assertThrows(BusinessValidationException.class, () -> InventoryValidator.validateProduct(p));

        p.setMinimumStock(new BigDecimal("5.250"));
        p.setSku("   ");
        assertThrows(BusinessValidationException.class, () -> InventoryValidator.validateProduct(p));
    }

    private Product createValidProduct() {
        Product p = new Product();
        p.setProductName("Wireless Mouse");
        p.setSku("WM-100");
        p.setUnit("Piece");
        p.setPurchasePrice(new BigDecimal("250.00"));
        p.setSellingPrice(new BigDecimal("499.00"));
        p.setMinimumStock(new BigDecimal("5.000"));
        p.setGstRate(new BigDecimal("18.00"));
        p.setHsnCode("8471");
        return p;
    }
}
