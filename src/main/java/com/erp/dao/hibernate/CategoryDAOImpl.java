package com.erp.dao.hibernate;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.erp.dao.CategoryDAO;
import com.erp.entity.Category;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Repository
public class CategoryDAOImpl implements CategoryDAO {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public void save(Category category) {
        entityManager.persist(category);
    }

    @Override
    public Optional<Category> findById(int id) {
        return Optional.ofNullable(
            entityManager.find(Category.class, id)
        );
    }

    @Override
    public List<Category> findAll() {

        return entityManager.createQuery(
            "FROM Category c ORDER BY c.categoryName ASC", Category.class
        ).getResultList();
    }

    @Override
    public List<Category> findActiveCategories() {

        return entityManager.createQuery(
            "FROM Category c WHERE c.status = true ORDER BY c.categoryName ASC",
            Category.class
        ).getResultList();
    }

    @Override
    public void update(Category category) {
        entityManager.merge(category);
    }

    @Override
    public void deactivate(int id) {

        Category category =
            entityManager.find(Category.class, id);

        if (category != null) {
            category.setStatus(false);
        }
    }

    @Override
    public void restore(int id) {

        Category category =
            entityManager.find(Category.class, id);

        if (category != null) {
            category.setStatus(true);
        }
    }

    @Override
    public boolean existsByName(String name) {

        Long count = entityManager.createQuery(
            "SELECT COUNT(c) FROM Category c " +
            "WHERE c.categoryName = :name",
            Long.class
        )
        .setParameter("name", name)
        .getSingleResult();

        return count > 0;
    }
}