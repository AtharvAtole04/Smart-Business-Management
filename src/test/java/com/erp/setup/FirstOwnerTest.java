package com.erp.setup;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.h2.jdbcx.JdbcDataSource;
import static org.junit.jupiter.api.Assertions.assertEquals;

class FirstOwnerTest {
    @Test void onlyCreatesFirstOwner() {
        var source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:setup;MODE=MySQL;DB_CLOSE_DELAY=-1");
        var db = new JdbcTemplate(source);
        db.execute("CREATE TABLE roles(role_id INT PRIMARY KEY, role_name VARCHAR)");
        db.execute("INSERT INTO roles VALUES (7,'OWNER'),(8,'EMPLOYEE')");
        db.execute("CREATE TABLE users(user_id INT AUTO_INCREMENT PRIMARY KEY, role_id INT, full_name VARCHAR, email VARCHAR, password_hash VARCHAR, status INT)");
        assertEquals(1, FirstOwner.create(db, "Owner", "owner@example.test", "test-hash"));
        assertEquals(0, FirstOwner.create(db, "Another", "other@example.test", "test-hash"));
        assertEquals(7, db.queryForObject("SELECT role_id FROM users", Integer.class));
    }
}
