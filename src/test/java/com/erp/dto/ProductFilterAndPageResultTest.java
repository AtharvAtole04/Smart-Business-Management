package com.erp.dto;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.erp.enums.ProductSortField;
import com.erp.enums.SortDirection;
import com.erp.enums.StockFilterType;

class ProductFilterAndPageResultTest {

    @Test
    void filterNormalizationAppliesSafeDefaults() {
        ProductFilterDTO filter = new ProductFilterDTO();
        filter.setKeyword("  laptop  ");
        filter.setCategoryId(-2);
        filter.setPage(0);
        filter.setSize(99);
        filter.setSortByParam("INVALID_FIELD");

        filter.normalize();

        assertEquals("laptop", filter.getKeyword());
        assertNull(filter.getCategoryId());
        assertEquals(1, filter.getPage());
        assertEquals(10, filter.getSize());
        assertEquals(ProductSortField.CREATED_AT, filter.getSortBy());
        assertEquals(SortDirection.DESC, filter.getSortDir());
        assertEquals(StockFilterType.ALL, filter.getStockFilter());
    }

    @Test
    void pageResultComputesBoundsCorrectly() {
        PageResultDTO<String> page = new PageResultDTO<>(List.of("A", "B"), 2, 10, 12);
        assertEquals(2, page.getPage());
        assertEquals(2, page.getTotalPages());
        assertTrue(page.isHasPrevious());
        assertFalse(page.isHasNext());
        assertEquals(11, page.getStartRecord());
        assertEquals(12, page.getEndRecord());
    }

    @Test
    void emptyPageResultHandlesZeroElements() {
        PageResultDTO<String> empty = new PageResultDTO<>(List.of(), 1, 10, 0);
        assertEquals(0, empty.getTotalPages());
        assertEquals(0, empty.getStartRecord());
        assertEquals(0, empty.getEndRecord());
        assertFalse(empty.isHasPrevious());
        assertFalse(empty.isHasNext());
    }
}
