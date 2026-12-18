package com.erp.dao;

import java.util.List;
import java.util.Optional;
import com.erp.entity.Category;

public interface CategoryDAO {

    void save(Category category);

    Optional<Category> findById(int id);

    List<Category> findAll();

    List<Category> findActiveCategories();

    void update(Category category);

    void deactivate(int id);

    void restore(int id);

    boolean existsByName(String name);
}