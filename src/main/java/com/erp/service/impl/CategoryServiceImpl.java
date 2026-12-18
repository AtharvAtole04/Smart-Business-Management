package com.erp.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.erp.dao.CategoryDAO;
import com.erp.dao.ProductDAO;
import com.erp.entity.Category;
import com.erp.exception.BusinessValidationException;
import com.erp.exception.DuplicateResourceException;
import com.erp.exception.ResourceNotFoundException;
import com.erp.service.CategoryService;
import com.erp.validation.InventoryValidator;

@Service
@Transactional
public class CategoryServiceImpl implements CategoryService {

    private final CategoryDAO categoryDAO;
    private final ProductDAO productDAO;

    public CategoryServiceImpl(CategoryDAO categoryDAO, ProductDAO productDAO) {
        this.categoryDAO = categoryDAO;
        this.productDAO = productDAO;
    }

    @Override
    public void saveCategory(Category category) {

        InventoryValidator.validateCategory(category);

        if (categoryDAO.existsByName(category.getCategoryName())) {
            throw new DuplicateResourceException("Category already exists!");
        }

        category.setStatus(true);
        categoryDAO.save(category);
    }

    @Override
    @Transactional(readOnly = true)
    public Category getCategoryById(int id) {

        InventoryValidator.validateId(id, "category");

        return categoryDAO.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found!"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Category> getAllCategories() {
        return categoryDAO.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Category> getActiveCategories() {
        return categoryDAO.findActiveCategories();
    }

    @Override
    public void updateCategory(Category category) {

        if (category == null) {
            throw new BusinessValidationException("Category is required!");
        }

        InventoryValidator.validateId(category.getCategoryId(), "category");
        InventoryValidator.validateCategory(category);

        Category existing = getCategoryById(category.getCategoryId());

        if (!existing.getCategoryName().equalsIgnoreCase(category.getCategoryName())
                && categoryDAO.existsByName(category.getCategoryName())) {

            throw new DuplicateResourceException("Category name already exists!");
        }

        existing.setCategoryName(category.getCategoryName());
        existing.setDescription(category.getDescription());
    }

    @Override
    public void deactivateCategory(int id) {

        Category category = getCategoryById(id);

        if (!Boolean.TRUE.equals(category.getStatus())) {
            throw new BusinessValidationException("Category is already inactive!");
        }

        long activeProducts = productDAO.countActiveByCategoryId(id);
        if (activeProducts > 0) {
            throw new BusinessValidationException(
                    "Cannot deactivate category while " + activeProducts
                            + " active product(s) are assigned to it. Deactivate or reassign those products first.");
        }

        categoryDAO.deactivate(id);
    }

    @Override
    public void restoreCategory(int id) {

        Category category = getCategoryById(id);

        if (Boolean.TRUE.equals(category.getStatus())) {
            throw new BusinessValidationException("Category is already active!");
        }

        categoryDAO.restore(id);
    }
}
