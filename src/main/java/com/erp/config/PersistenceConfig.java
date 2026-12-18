package com.erp.config;

import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Enumeration;
import java.util.Properties;
import javax.sql.DataSource;

import org.springframework.beans.factory.DisposableBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import jakarta.persistence.EntityManagerFactory;

@Configuration
@EnableTransactionManagement
@PropertySource(value = "classpath:application.properties", ignoreResourceNotFound = true)
public class PersistenceConfig implements DisposableBean {

    private final Environment env;

    public PersistenceConfig(Environment env) {
        this.env = env;
    }

    // Database connection pool
    @Bean(destroyMethod = "close")
    public DataSource dataSource() {

        String driver = env.getProperty("db.driver", "com.mysql.cj.jdbc.Driver");
        String jdbcUrl = firstNonBlank(
            env.getProperty("DB_URL"),
            env.getProperty("db.url"),
            "jdbc:mysql://localhost:3306/smart_business_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8"
        );
        String username = firstNonBlank(
            env.getProperty("DB_USERNAME"),
            env.getProperty("db.username")
        );
        String password = firstNonBlank(
            env.getProperty("DB_PASSWORD"),
            env.getProperty("db.password")
        );

        if (username == null) {
            throw new IllegalStateException(
                "Database username not configured. Set db.username in src/main/resources/application.properties or DB_USERNAME environment variable."
            );
        }

        HikariConfig config = new HikariConfig();
        config.setDriverClassName(driver);
        config.setJdbcUrl(jdbcUrl);
        config.setUsername(username);
        config.setPassword(password != null ? password : "");

        config.setPoolName(env.getProperty("hikari.poolName", "SmartBusinessHikariPool"));
        config.setMaximumPoolSize(env.getProperty("hikari.maximumPoolSize", Integer.class, 10));
        config.setMinimumIdle(env.getProperty("hikari.minimumIdle", Integer.class, 2));

        return new HikariDataSource(config);
    }

    // Hibernate EntityManagerFactory
    @Bean
    public LocalContainerEntityManagerFactoryBean
            entityManagerFactory(DataSource dataSource) {

        LocalContainerEntityManagerFactoryBean factory =
            new LocalContainerEntityManagerFactoryBean();

        factory.setDataSource(dataSource);
        factory.setPackagesToScan("com.erp.entity");
        factory.setJpaVendorAdapter(new HibernateJpaVendorAdapter());

        Properties properties = new Properties();
        properties.put("hibernate.dialect",
            env.getProperty("hibernate.dialect", "org.hibernate.dialect.MySQLDialect"));
        properties.put("hibernate.hbm2ddl.auto", "validate");
        properties.put("hibernate.show_sql",
            env.getProperty("hibernate.show_sql", "true"));
        properties.put("hibernate.format_sql",
            env.getProperty("hibernate.format_sql", "true"));

        factory.setJpaProperties(properties);

        return factory;
    }

    // Transaction management
    @Bean
    public JpaTransactionManager transactionManager(
            EntityManagerFactory entityManagerFactory) {

        return new JpaTransactionManager(entityManagerFactory);
    }

    // Shared JdbcTemplate for reporting and aggregate queries
    @Bean
    public JdbcTemplate jdbcTemplate(DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    @Override
    public void destroy() {
        ClassLoader appClassLoader = PersistenceConfig.class.getClassLoader();
        Enumeration<Driver> drivers = DriverManager.getDrivers();
        while (drivers.hasMoreElements()) {
            Driver driver = drivers.nextElement();
            if (driver.getClass().getClassLoader() == appClassLoader) {
                try {
                    DriverManager.deregisterDriver(driver);
                } catch (SQLException ignored) {
                    // Best-effort cleanup on webapp shutdown
                }
            }
        }
        AbandonedConnectionCleanupThread.checkedShutdown();
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return null;
    }
}