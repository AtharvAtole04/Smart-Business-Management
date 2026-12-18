package com.erp.service.impl;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.erp.dao.CategoryDAO;
import com.erp.dao.ProductDAO;
import com.erp.dao.jdbc.InventorySummaryDAO;
import com.erp.dto.InventorySummaryDTO;
import com.erp.dto.PageResultDTO;
import com.erp.dto.ProductFilterDTO;
import com.erp.entity.Category;
import com.erp.entity.Product;
import com.erp.exception.BusinessValidationException;
import com.erp.exception.DuplicateResourceException;
import com.erp.exception.ResourceNotFoundException;
import com.erp.service.ProductService;
import com.erp.validation.InventoryValidator;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductDAO productDAO;
    private final CategoryDAO categoryDAO;
    private final InventorySummaryDAO inventorySummaryDAO;

    public ProductServiceImpl(ProductDAO productDAO,
                              CategoryDAO categoryDAO,
                              InventorySummaryDAO inventorySummaryDAO) {
        this.productDAO = productDAO;
        this.categoryDAO = categoryDAO;
        this.inventorySummaryDAO = inventorySummaryDAO;
    }

    @Override
    public void saveProduct(Product product) {

        InventoryValidator.validateProduct(product);

        if (productDAO.existsBySku(product.getSku())) {
            throw new DuplicateResourceException("Product SKU already exists!");
        }

        Category category = validateActiveCategory(product);

        product.setCategory(category);
        product.setStatus(true);
        product.setStockQuantity(BigDecimal.ZERO);

        productDAO.save(product);
    }

    @Override
    @Transactional(readOnly = true)
    public Product getProductById(int id) {

        InventoryValidator.validateId(id, "product");

        return productDAO.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found!"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        return productDAO.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Product getProductBySku(String sku) {
        if (sku == null || sku.isBlank()) {
            throw new BusinessValidationException("SKU is required!");
        }
        return productDAO.findBySku(sku.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Product SKU not found!"));
    }

    @Override
    public void updateProduct(Product product) {

        if (product == null) {
            throw new BusinessValidationException("Product is required!");
        }

        InventoryValidator.validateId(product.getProductId(), "product");
        InventoryValidator.validateProduct(product);

        Product existing = getProductById(product.getProductId());

        if (!existing.getSku().equalsIgnoreCase(product.getSku())
                && productDAO.existsBySku(product.getSku())) {
            throw new DuplicateResourceException("Product SKU already exists!");
        }

        Category category = validateActiveCategory(product);

        existing.setCategory(category);
        existing.setProductName(product.getProductName());
        existing.setSku(product.getSku());
        existing.setDescription(product.getDescription());
        existing.setUnit(product.getUnit());
        existing.setPurchasePrice(product.getPurchasePrice());
        existing.setSellingPrice(product.getSellingPrice());
        existing.setMinimumStock(product.getMinimumStock());
        existing.setGstRate(product.getGstRate());
        existing.setHsnCode(product.getHsnCode());
    }

    @Override
    public void deactivateProduct(int id) {

        Product product = getProductById(id);

        if (!Boolean.TRUE.equals(product.getStatus())) {
            throw new BusinessValidationException("Product is already inactive!");
        }

        if (product.getStockQuantity() != null
                && product.getStockQuantity().compareTo(BigDecimal.ZERO) > 0) {
            throw new BusinessValidationException(
                    "Cannot deactivate a product with remaining stock!");
        }

        productDAO.deactivate(id);
    }

    @Override
    public void restoreProduct(int id) {

        Product product = getProductById(id);

        if (Boolean.TRUE.equals(product.getStatus())) {
            throw new BusinessValidationException("Product is already active!");
        }

        if (product.getCategory() == null
                || !Boolean.TRUE.equals(product.getCategory().getStatus())) {
            throw new BusinessValidationException("Restore the product category first!");
        }

        productDAO.restore(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> getProductsByCategory(int categoryId) {
        InventoryValidator.validateId(categoryId, "category");
        return productDAO.findByCategory(categoryId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> getLowStockProducts() {
        return productDAO.findLowStockProducts();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> getActiveProducts() {
        return productDAO.findActiveProducts();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> searchProducts(String name) {
        if (name == null || name.isBlank()) {
            return productDAO.findAll();
        }
        return productDAO.searchByName(name.trim());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResultDTO<Product> getProducts(ProductFilterDTO filter) {
        ProductFilterDTO effectiveFilter = filter != null ? filter : new ProductFilterDTO();
        effectiveFilter.normalize();

        long totalElements = productDAO.countFiltered(effectiveFilter);
        if (totalElements == 0) {
            return new PageResultDTO<>(Collections.emptyList(), 1, effectiveFilter.getSize(), 0);
        }

        int totalPages = (int) Math.ceil((double) totalElements / effectiveFilter.getSize());
        if (effectiveFilter.getPage() > totalPages) {
            effectiveFilter.setPage(totalPages);
        }

        List<Product> products = productDAO.findFiltered(effectiveFilter);
        return new PageResultDTO<>(
                products,
                effectiveFilter.getPage(),
                effectiveFilter.getSize(),
                totalElements
        );
    }

    @Override
    @Transactional(readOnly = true)
    public InventorySummaryDTO getInventorySummary() {
        return inventorySummaryDAO.getInventorySummary();
    }

    private Category validateActiveCategory(Product product) {

        if (product.getCategory() == null
                || product.getCategory().getCategoryId() == null) {
            throw new BusinessValidationException("Category is required!");
        }

        InventoryValidator.validateId(product.getCategory().getCategoryId(), "category");

        Category category = categoryDAO.findById(product.getCategory().getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found!"));

        if (!Boolean.TRUE.equals(category.getStatus())) {
            throw new BusinessValidationException("Cannot assign product to an inactive category!");
        }

        return category;
    }
}
