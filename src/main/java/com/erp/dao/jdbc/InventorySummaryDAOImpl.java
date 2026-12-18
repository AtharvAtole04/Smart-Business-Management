package com.erp.dao.jdbc;

import java.math.BigDecimal;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.erp.dto.InventorySummaryDTO;

@Repository
public class InventorySummaryDAOImpl implements InventorySummaryDAO {

    private static final String SUMMARY_SQL = """
            SELECT
                COUNT(*) AS total_products,
                COALESCE(SUM(CASE WHEN status = 1 THEN 1 ELSE 0 END), 0) AS active_products,
                COALESCE(SUM(CASE WHEN status = 0 THEN 1 ELSE 0 END), 0) AS inactive_products,
                COALESCE(SUM(CASE WHEN status = 1 AND stock_quantity <= minimum_stock THEN 1 ELSE 0 END), 0) AS low_stock_active_products,
                COALESCE(SUM(CASE WHEN status = 1 AND stock_quantity <= 0 THEN 1 ELSE 0 END), 0) AS out_of_stock_active_products,
                COALESCE(SUM(CASE WHEN status = 1 THEN stock_quantity * purchase_price ELSE 0 END), 0.00) AS estimated_inventory_value
            FROM products
            """;

    private final JdbcTemplate jdbcTemplate;

    public InventorySummaryDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public InventorySummaryDTO getInventorySummary() {
        return jdbcTemplate.queryForObject(SUMMARY_SQL, (rs, rowNum) -> {
            InventorySummaryDTO summary = new InventorySummaryDTO();
            summary.setTotalProducts(rs.getLong("total_products"));
            summary.setActiveProducts(rs.getLong("active_products"));
            summary.setInactiveProducts(rs.getLong("inactive_products"));
            summary.setLowStockActiveProducts(rs.getLong("low_stock_active_products"));
            summary.setOutOfStockActiveProducts(rs.getLong("out_of_stock_active_products"));
            BigDecimal value = rs.getBigDecimal("estimated_inventory_value");
            summary.setEstimatedInventoryValue(value != null ? value : BigDecimal.ZERO);
            return summary;
        });
    }
}
