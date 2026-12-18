package com.erp.service;

import java.util.List;
import com.erp.entity.Category;

public interface CategoryService {

    void saveCategory(Category category);

    Category getCategoryById(int id);

    List<Category> getAllCategories();

    List<Category> getActiveCategories();

    void updateCategory(Category category);

    void deactivateCategory(int id);

    void restoreCategory(int id);
}