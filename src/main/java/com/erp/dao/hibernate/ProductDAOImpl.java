package com.erp.dao.hibernate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.erp.dao.ProductDAO;
import com.erp.dto.ProductFilterDTO;
import com.erp.entity.Product;
import com.erp.enums.ProductSortField;
import com.erp.enums.SortDirection;
import com.erp.enums.StockFilterType;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

@Repository
public class ProductDAOImpl implements ProductDAO {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public void save(Product product) {
        entityManager.persist(product);
    }

    @Override
    public Optional<Product> findById(int id) {

        return entityManager.createQuery(
            "SELECT p FROM Product p JOIN FETCH p.category WHERE p.productId = :id",
            Product.class
        )
        .setParameter("id", id)
        .getResultList()
        .stream()
        .findFirst();
    }

    @Override
    public List<Product> findAll() {

        return entityManager.createQuery(
            "SELECT p FROM Product p " +
            "JOIN FETCH p.category",
            Product.class
        ).getResultList();
    }

    @Override
    public Optional<Product> findBySku(String sku) {

        return entityManager.createQuery(
            "SELECT p FROM Product p JOIN FETCH p.category WHERE p.sku = :sku",
            Product.class
        )
        .setParameter("sku", sku)
        .getResultList()
        .stream()
        .findFirst();
    }

    @Override
    public void update(Product product) {
        entityManager.merge(product);
    }

    @Override
    public void deactivate(int id) {

        Product product =
            entityManager.find(Product.class, id);

        if (product != null) {
            product.setStatus(false);
        }
    }

    @Override
    public List<Product> findByCategory(int categoryId) {

        return entityManager.createQuery(
            "SELECT p FROM Product p JOIN FETCH p.category " +
            "WHERE p.category.categoryId = :id",
            Product.class
        )
        .setParameter("id", categoryId)
        .getResultList();
    }

    @Override
    public List<Product> findLowStockProducts() {

        return entityManager.createQuery(
            "SELECT p FROM Product p JOIN FETCH p.category " +
            "WHERE p.stockQuantity <= p.minimumStock " +
            "AND p.status = true",
            Product.class
        ).getResultList();
    }

    @Override
    public List<Product> findActiveProducts() {

        return entityManager.createQuery(
            "SELECT p FROM Product p JOIN FETCH p.category WHERE p.status = true",
            Product.class
        ).getResultList();
    }

    @Override
    public List<Product> searchByName(String name) {

        return entityManager.createQuery(
            "SELECT p FROM Product p JOIN FETCH p.category " +
            "WHERE LOWER(p.productName) LIKE LOWER(:name)",
            Product.class
        )
        .setParameter("name", "%" + name + "%")
        .getResultList();
    }
    @Override
    public void restore(int id) {

        Product product = entityManager.find(Product.class, id);

        if (product == null) {
            throw new IllegalArgumentException("Product not found!");
        }

        product.setStatus(true);
    }

    @Override
    public boolean existsBySku(String sku) {

        Long count = entityManager.createQuery(
            "SELECT COUNT(p) FROM Product p " +
            "WHERE p.sku = :sku",
            Long.class
        )
        .setParameter("sku", sku)
        .getSingleResult();

        return count > 0;
    }

    @Override
    public List<Product> findFiltered(ProductFilterDTO filter) {
        Map<String, Object> params = new HashMap<>();
        String whereClause = buildFilterWhereClause(filter, params);

        ProductSortField sortBy = filter.getSortBy() != null
                ? filter.getSortBy()
                : ProductSortField.CREATED_AT;
        SortDirection sortDir = filter.getSortDir() != null
                ? filter.getSortDir()
                : SortDirection.DESC;

        String jpql = "SELECT p FROM Product p JOIN FETCH p.category "
                + whereClause
                + " ORDER BY " + sortBy.getJpqlPath() + " " + sortDir.name()
                + ", p.productId " + sortDir.name();

        TypedQuery<Product> query = entityManager.createQuery(jpql, Product.class);
        applyParameters(query, params);
        query.setFirstResult((filter.getPage() - 1) * filter.getSize());
        query.setMaxResults(filter.getSize());
        return query.getResultList();
    }

    @Override
    public long countFiltered(ProductFilterDTO filter) {
        Map<String, Object> params = new HashMap<>();
        String whereClause = buildFilterWhereClause(filter, params);

        String jpql = "SELECT COUNT(p) FROM Product p " + whereClause;
        TypedQuery<Long> query = entityManager.createQuery(jpql, Long.class);
        applyParameters(query, params);
        return query.getSingleResult();
    }

    @Override
    public long countActiveByCategoryId(int categoryId) {
        return entityManager.createQuery(
                "SELECT COUNT(p) FROM Product p WHERE p.category.categoryId = :categoryId AND p.status = true",
                Long.class
        )
        .setParameter("categoryId", categoryId)
        .getSingleResult();
    }

    private String buildFilterWhereClause(ProductFilterDTO filter, Map<String, Object> params) {
        StringBuilder where = new StringBuilder("WHERE 1=1");

        if (filter.getKeyword() != null) {
            where.append(" AND (LOWER(p.productName) LIKE LOWER(:keyword) OR LOWER(p.sku) LIKE LOWER(:keyword))");
            params.put("keyword", "%" + filter.getKeyword() + "%");
        }

        if (filter.getCategoryId() != null) {
            where.append(" AND p.category.categoryId = :categoryId");
            params.put("categoryId", filter.getCategoryId());
        }

        if (filter.getStatus() != null) {
            where.append(" AND p.status = :status");
            params.put("status", filter.getStatus());
        }

        StockFilterType stockFilter = filter.getStockFilter() != null
                ? filter.getStockFilter()
                : StockFilterType.ALL;

        switch (stockFilter) {
            case IN_STOCK -> where.append(" AND p.stockQuantity > 0");
            case LOW_STOCK -> where.append(" AND p.stockQuantity <= p.minimumStock");
            case OUT_OF_STOCK -> where.append(" AND p.stockQuantity <= 0");
            case ALL -> { }
        }

        return where.toString();
    }

    private void applyParameters(TypedQuery<?> query, Map<String, Object> params) {
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            query.setParameter(entry.getKey(), entry.getValue());
        }
    }
}