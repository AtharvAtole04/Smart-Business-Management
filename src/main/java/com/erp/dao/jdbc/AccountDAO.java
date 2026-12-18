package com.erp.dao.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Repository;
import org.springframework.security.core.authority.AuthorityUtils;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Repository
public class AccountDAO implements UserDetailsService {
    private final JdbcTemplate jdbc;

    public AccountDAO(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        return jdbc.query("""
                SELECT user_id, email, password_hash, status, role_name
                FROM users JOIN roles USING (role_id) WHERE email = ?
                """, (rs, i) -> new Account(rs.getInt("user_id"), rs.getString("email"),
                        rs.getString("password_hash"), rs.getBoolean("status"), rs.getString("role_name")), email)
                .stream().findFirst().orElseThrow(() -> new UsernameNotFoundException("Unknown account"));
    }

    public static final class Account extends User {
        private final int id;
        private final byte[] revision;

        Account(int id, String email, String hash, boolean enabled, String role) {
            super(email, hash, enabled, true, true, true, AuthorityUtils.createAuthorityList("ROLE_" + role));
            this.id = id;
            this.revision = revision(hash);
        }

        public int getId() { return id; }

        // Spring erases the password after login. Keep only a fingerprint to detect resets.
        private static byte[] revision(String hash) {
            try {
                return MessageDigest.getInstance("SHA-256").digest(hash.getBytes(StandardCharsets.UTF_8));
            } catch (NoSuchAlgorithmException ex) {
                throw new IllegalStateException(ex);
            }
        }
    }

    public boolean stillActive(Account account) {
        return jdbc.query("""
                SELECT password_hash, role_name, email FROM users JOIN roles USING (role_id)
                WHERE user_id = ? AND status = 1
                """, rs -> rs.next() && account.getUsername().equals(rs.getString("email"))
                        && account.getAuthorities().iterator().next().getAuthority().equals("ROLE_" + rs.getString("role_name"))
                        && MessageDigest.isEqual(account.revision, Account.revision(rs.getString("password_hash"))),
                account.id);
    }

    public void record(String action, String email, String address) {
        jdbc.update("""
                INSERT INTO audit_logs (user_id, action, module_name, ip_address)
                VALUES ((SELECT user_id FROM users WHERE email = ?), ?, 'AUTH', ?)
                """, email, action, address);
    }

    public void markLogin(String email) {
        jdbc.update("UPDATE users SET last_login = CURRENT_TIMESTAMP WHERE email = ?", email);
    }
}
