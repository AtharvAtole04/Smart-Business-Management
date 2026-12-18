package com.erp.dao;

import java.util.List;
import java.util.Optional;

import com.erp.dto.ProductFilterDTO;
import com.erp.entity.Product;

public interface ProductDAO {

    // Create product
    void save(Product product);

    // Get product by ID
    Optional<Product> findById(int id);

    // Get all products
    List<Product> findAll();

    // Get product by SKU
    Optional<Product> findBySku(String sku);

    // Update product
    void update(Product product);

    // Soft delete product
    void deactivate(int id);

    // Get products by category
    List<Product> findByCategory(int categoryId);

    // Get low-stock products
    List<Product> findLowStockProducts();

    // Get active products
    List<Product> findActiveProducts();
    
    void restore(int id);

    // Search products by name
    List<Product> searchByName(String name);

    // Check duplicate SKU
    boolean existsBySku(String sku);

    // Filtered, sorted, and paginated products
    List<Product> findFiltered(ProductFilterDTO filter);

    // Count products matching filter criteria
    long countFiltered(ProductFilterDTO filter);

    // Count active products belonging to a category
    long countActiveByCategoryId(int categoryId);
}