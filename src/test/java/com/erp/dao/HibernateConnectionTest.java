package com.erp.dao;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation
    .AnnotationConfigApplicationContext;

import com.erp.config.RootConfig;

import static org.junit.jupiter.api.Assertions.*;

public class HibernateConnectionTest {

    @Test
    public void testConnection() {

        try (AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext(
                    RootConfig.class)) {

            ProductDAO productDAO =
                context.getBean(ProductDAO.class);

            CategoryDAO categoryDAO =
                context.getBean(CategoryDAO.class);

            assertNotNull(productDAO);
            assertNotNull(categoryDAO);

            System.out.println("Hibernate connected successfully!");

            System.out.println("Total products: " +
                productDAO.findAll().size());

            System.out.println("Total categories: " +
                categoryDAO.findAll().size());
        }
    }
}