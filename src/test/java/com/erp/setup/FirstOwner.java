package com.erp.setup;

import java.io.Console;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.io.support.ResourcePropertySource;
import com.erp.config.PersistenceConfig;
import com.zaxxer.hikari.HikariDataSource;

/** Local console only. This class is excluded from the WAR. */
public final class FirstOwner {
    public static void main(String[] args) throws Exception {
        Console console = System.console();
        if (console == null) throw new IllegalStateException("Run from an interactive terminal.");
        var env = new StandardEnvironment();
        env.getPropertySources().addLast(new ResourcePropertySource("classpath:application.properties"));
        try (var pool = (HikariDataSource) new PersistenceConfig(env).dataSource()) {
            var db = new JdbcTemplate(pool);
            if (db.queryForObject("SELECT COUNT(*) FROM users", Long.class) != 0) {
                console.printf("Setup stopped. Accounts already exist.%n");
                return;
            }
            String name = console.readLine("Owner name: ").strip();
            String email = console.readLine("Email: ").strip();
            if (name.isBlank() || name.length() > 100 || email.length() > 150
                    || !email.matches("[^\\s@]+@[^\\s@]+")) {
                throw new IllegalArgumentException("Enter a name and valid email.");
            }
            char[] password = console.readPassword("Password (at least 15 characters): ");
            char[] check = console.readPassword("Confirm password: ");
            try {
                if (!Arrays.equals(password, check) || password.length < 15 ||
                        new String(password).getBytes(StandardCharsets.UTF_8).length > 72) {
                    throw new IllegalArgumentException("Passwords must match and be 15+ characters, up to 72 UTF-8 bytes.");
                }
                int count = create(db, name, email, new BCryptPasswordEncoder(12).encode(new String(password)));
                console.printf(count == 1 ? "Owner created.%n" : "Check the OWNER role and existing accounts.%n");
            } finally {
                Arrays.fill(password, '\0');
                Arrays.fill(check, '\0');
            }
        }
    }

    static int create(JdbcTemplate db, String name, String email, String hash) {
        return db.update("""
                INSERT INTO users (role_id, full_name, email, password_hash, status)
                SELECT r.role_id, ?, ?, ?, 1 FROM roles r LEFT JOIN users u ON 1=1
                WHERE r.role_name = 'OWNER' AND u.user_id IS NULL
                """, name, email, hash);
    }
}
