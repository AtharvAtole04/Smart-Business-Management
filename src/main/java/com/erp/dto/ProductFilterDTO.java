package com.erp.dto;

import java.util.Set;

import com.erp.enums.ProductSortField;
import com.erp.enums.SortDirection;
import com.erp.enums.StockFilterType;

public class ProductFilterDTO {

    public static final int DEFAULT_PAGE = 1;
    public static final int DEFAULT_SIZE = 10;
    public static final Set<Integer> ALLOWED_PAGE_SIZES = Set.of(10, 25, 50);

    private String keyword;
    private Integer categoryId;
    private Boolean status;
    private StockFilterType stockFilter = StockFilterType.ALL;
    private ProductSortField sortBy = ProductSortField.CREATED_AT;
    private SortDirection sortDir = SortDirection.DESC;
    private int page = DEFAULT_PAGE;
    private int size = DEFAULT_SIZE;

    public void normalize() {
        if (keyword != null) {
            keyword = keyword.trim();
            if (keyword.isEmpty()) {
                keyword = null;
            }
        }
        if (categoryId != null && categoryId <= 0) {
            categoryId = null;
        }
        if (stockFilter == null) {
            stockFilter = StockFilterType.ALL;
        }
        if (sortBy == null) {
            sortBy = ProductSortField.CREATED_AT;
        }
        if (sortDir == null) {
            sortDir = SortDirection.DESC;
        }
        if (page < 1) {
            page = DEFAULT_PAGE;
        }
        if (!ALLOWED_PAGE_SIZES.contains(size)) {
            size = DEFAULT_SIZE;
        }
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public Boolean getStatus() {
        return status;
    }

    public void setStatus(Boolean status) {
        this.status = status;
    }

    public StockFilterType getStockFilter() {
        return stockFilter;
    }

    public void setStockFilter(StockFilterType stockFilter) {
        this.stockFilter = stockFilter != null ? stockFilter : StockFilterType.ALL;
    }

    public ProductSortField getSortBy() {
        return sortBy;
    }

    public void setSortBy(ProductSortField sortBy) {
        this.sortBy = sortBy != null ? sortBy : ProductSortField.CREATED_AT;
    }

    public void setSortByParam(String sortByParam) {
        this.sortBy = ProductSortField.fromParam(sortByParam);
    }

    public SortDirection getSortDir() {
        return sortDir;
    }

    public void setSortDir(SortDirection sortDir) {
        this.sortDir = sortDir != null ? sortDir : SortDirection.DESC;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public boolean hasActiveFilters() {
        return keyword != null
                || categoryId != null
                || status != null
                || (stockFilter != null && stockFilter != StockFilterType.ALL);
    }
}
