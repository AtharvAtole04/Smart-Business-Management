package com.erp.dao.jdbc;

import com.erp.dto.PageResultDTO;
import com.erp.exception.BusinessValidationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Map;

@Repository
public class UserAdminDAO {
    private final JdbcTemplate db;
    private static final String FIELDS = """
            SELECT user_id, full_name, email, phone, role_name, status, last_login
            FROM users JOIN roles USING (role_id)
            """;

    public UserAdminDAO(JdbcTemplate db) { this.db = db; }

    public PageResultDTO<Map<String,Object>> list(String q, String role, String state, int page) {
        String where = """
                WHERE (LOCATE(LOWER(?), LOWER(full_name)) > 0 OR LOCATE(LOWER(?), LOWER(email)) > 0)
                AND (? = '' OR role_name = ?) AND (? = '' OR status = ?)
                """;
        int active = state.equals("active") ? 1 : 0;
        long count = db.queryForObject("SELECT COUNT(*) FROM users JOIN roles USING (role_id) " + where,
                Long.class, q, q, role, role, state, active);
        int current = Math.max(1, Math.min(page, (int)((count + 9) / 10)));
        var rows = db.queryForList(FIELDS + where + " ORDER BY full_name, user_id LIMIT 10 OFFSET ?",
                q, q, role, role, state, active, (current - 1L) * 10);
        // JDBC drivers may expose TINYINT(1) as either a number or a Boolean.
        rows.forEach(row -> row.compute("status", (key, value) ->
                value instanceof Number flag ? flag.intValue() == 1 : Boolean.TRUE.equals(value)));
        return new PageResultDTO<>(rows, current, 10, count);
    }

    public Map<String,Object> find(int id) {
        return db.queryForList(FIELDS + " WHERE user_id = ?", id).stream().findFirst()
                .orElseThrow(() -> new BusinessValidationException("Account not found."));
    }

    public List<Map<String,Object>> history(int id) {
        return db.queryForList("""
                SELECT action, ip_address, created_at FROM audit_logs
                WHERE user_id = ? AND module_name = 'AUTH' ORDER BY log_id DESC LIMIT 50
                """, id);
    }

    public void lockOwner(int actor) {
        if (db.queryForList("""
                SELECT user_id FROM users WHERE user_id = ? AND status = 1
                AND role_id = (SELECT role_id FROM roles WHERE role_name = 'OWNER') FOR UPDATE
                """, actor).isEmpty()) throw new BusinessValidationException("An active owner is required.");
    }

    public int save(int id, String name, String email, String phone, String role, String hash) {
        int roleId = db.queryForObject("SELECT role_id FROM roles WHERE role_name = ?", Integer.class, role);
        if (id == 0) {
            db.update("INSERT INTO users(full_name,email,phone,role_id,password_hash,status) VALUES(?,?,?,?,?,1)",
                    name,email,phone,roleId,hash);
            return db.queryForObject("SELECT user_id FROM users WHERE email = ?", Integer.class, email);
        }
        db.update("UPDATE users SET full_name=?,email=?,phone=?,role_id=? WHERE user_id=?", name,email,phone,roleId,id);
        return id;
    }

    public void status(int id, boolean active) {
        db.update("UPDATE users SET status=? WHERE user_id=?", active, id);
    }

    public void password(int id, String hash) {
        db.update("UPDATE users SET password_hash=? WHERE user_id=?", hash, id);
    }

    public void audit(int actor, int target, String action) {
        db.update("INSERT INTO audit_logs(user_id,record_id,module_name,action) VALUES(?,?,'USERS',?)",
                actor, target, action);
    }
}
