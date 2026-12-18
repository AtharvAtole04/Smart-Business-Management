package com.erp.service;

import com.erp.dao.jdbc.UserAdminDAO;
import com.erp.dto.PageResultDTO;
import com.erp.exception.BusinessValidationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class UserAdminService {
    public static final List<String> ROLES = List.of("EMPLOYEE", "ACCOUNTANT", "OWNER");
    private final UserAdminDAO dao;
    private final PasswordEncoder encoder;

    public UserAdminService(UserAdminDAO dao, PasswordEncoder encoder) {
        this.dao = dao;
        this.encoder = encoder;
    }

    @Transactional(readOnly=true)
    public PageResultDTO<Map<String,Object>> list(String q, String role, String state, int page) {
        return dao.list(q.strip(), role, state, page);
    }

    @Transactional(readOnly=true)
    public Map<String,Object> find(int id) { return dao.find(id); }

    @Transactional(readOnly=true)
    public List<Map<String,Object>> history(int id) { return dao.history(id); }

    public void save(int actor, int id, String name, String email, String phone, String role,
                     String password, String confirm) {
        name = name.strip();
        email = email.strip();
        phone = phone.strip();
        if (name.isEmpty() || name.length() > 100) fail("Enter a name of up to 100 characters.");
        if (email.length() > 150 || !email.matches("[^@\\s]+@[^@\\s]+")) fail("Enter a valid email.");
        if (!phone.isEmpty() && !phone.matches("[+]?[0-9]{6,15}") || phone.length() > 15)
            fail("Use 6–15 digits, with an optional leading + and up to 15 characters total.");
        if (!ROLES.contains(role)) fail("Choose a valid role.");
        String hash = id == 0 ? hash(password, confirm) : null;
        dao.lockOwner(actor);
        if (id != 0) {
            var user = dao.find(id);
            if (id == actor && (!role.equals("OWNER") || !email.equals(user.get("email"))))
                fail("You cannot change your own role or email.");
        }
        int target = dao.save(id, name, email, phone.isEmpty() ? null : phone, role, hash);
        dao.audit(actor, target, id == 0 ? "USER_CREATED" : "USER_EDITED");
    }

    public void status(int actor, int id, boolean active) {
        if (actor == id) fail("You cannot change your own account status.");
        dao.lockOwner(actor);
        dao.find(id);
        dao.status(id, active);
        dao.audit(actor, id, active ? "USER_ACTIVATED" : "USER_DEACTIVATED");
    }

    public void reset(int actor, int id, String password, String confirm) {
        String hash = hash(password, confirm);
        dao.lockOwner(actor);
        dao.find(id);
        dao.password(id, hash);
        dao.audit(actor, id, "PASSWORD_RESET");
    }

    private String hash(String password, String confirm) {
        if (!password.equals(confirm)) fail("The passwords do not match.");
        if (password.isBlank() || password.codePointCount(0, password.length()) < 15
                || password.getBytes(StandardCharsets.UTF_8).length > 72)
            fail("Use at least 15 characters and at most 72 UTF-8 bytes.");
        return encoder.encode(password);
    }

    private static void fail(String message) { throw new BusinessValidationException(message); }
}
