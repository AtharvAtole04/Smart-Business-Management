package com.erp.service;

import java.util.List;

import com.erp.dto.InventorySummaryDTO;
import com.erp.dto.PageResultDTO;
import com.erp.dto.ProductFilterDTO;
import com.erp.entity.Product;

public interface ProductService {

    void saveProduct(Product product);

    Product getProductById(int id);

    List<Product> getAllProducts();

    Product getProductBySku(String sku);

    void updateProduct(Product product);
    
    void restoreProduct(int id);

    void deactivateProduct(int id);

    List<Product> getProductsByCategory(int categoryId);

    List<Product> getLowStockProducts();

    List<Product> getActiveProducts();

    List<Product> searchProducts(String name);

    PageResultDTO<Product> getProducts(ProductFilterDTO filter);

    InventorySummaryDTO getInventorySummary();
}