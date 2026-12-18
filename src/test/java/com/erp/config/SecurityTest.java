package com.erp.config;

import com.erp.dao.jdbc.AccountDAO;
import org.junit.jupiter.api.*;
import org.springframework.context.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.h2.jdbcx.JdbcDataSource;
import org.springframework.mock.web.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

class SecurityTest {
    @Configuration
    @EnableWebMvc
    @Import({SecurityConfig.class, AccountDAO.class, Routes.class, com.erp.dao.jdbc.UserAdminDAO.class,
            com.erp.service.UserAdminService.class, com.erp.controller.admin.UserAdminController.class})
    static class Config {
        @Bean BCryptPasswordEncoder encoder() { return new BCryptPasswordEncoder(4); }
        @Bean JdbcTemplate jdbc() {
            var source = new JdbcDataSource();
            source.setURL("jdbc:h2:mem:auth;MODE=MySQL;DB_CLOSE_DELAY=-1");
            return new JdbcTemplate(source);
        }
    }

    @RestController
    static class Routes {
        @RequestMapping("/**") String ok() { return "ok"; }
    }

    private static AnnotationConfigWebApplicationContext context;
    private static MockMvc mvc;
    private static JdbcTemplate db;

    @BeforeAll static void setup() {
        context = new AnnotationConfigWebApplicationContext();
        context.setServletContext(new MockServletContext());
        context.register(Config.class);
        context.refresh();
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        db = context.getBean(JdbcTemplate.class);
        db.execute("CREATE TABLE roles(role_id INT PRIMARY KEY, role_name VARCHAR)");
        db.execute("CREATE TABLE users(user_id INT AUTO_INCREMENT PRIMARY KEY, email VARCHAR UNIQUE, password_hash VARCHAR, status INT, role_id INT, last_login TIMESTAMP, full_name VARCHAR, phone VARCHAR)");
        db.execute("CREATE TABLE audit_logs(user_id INT, action VARCHAR, module_name VARCHAR, ip_address VARCHAR, log_id INT AUTO_INCREMENT PRIMARY KEY, record_id INT, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
        db.execute("INSERT INTO roles VALUES (1,'OWNER'),(2,'EMPLOYEE'),(3,'ACCOUNTANT')");
    }

    @AfterAll static void close() { context.close(); }

    @BeforeEach void seed() {
        db.update("DELETE FROM users");
        db.update("DELETE FROM audit_logs");
        String hash = new BCryptPasswordEncoder(4).encode("test-only");
        for (int id = 1; id <= 3; id++) {
            db.update("INSERT INTO users VALUES (?,?,?,1,?,NULL,'Test',NULL)", id, id+"@example.test", hash, id);
        }
    }

    private MockHttpSession login(int id) throws Exception {
        var result = mvc.perform(post("/login").with(csrf()).param("email", id+"@example.test")
                .param("password","test-only")).andReturn();
        assertEquals("/products", result.getResponse().getRedirectedUrl());
        return (MockHttpSession)result.getRequest().getSession(false);
    }

    @Test void loginRequired() throws Exception {
        assertEquals(200, mvc.perform(get("/login")).andReturn().getResponse().getStatus());
        for (var url : new String[]{"/", "/index.jsp", "/products", "/categories"}) {
            assertEquals("http://localhost/login", mvc.perform(get(url)).andReturn().getResponse().getRedirectedUrl());
        }
    }

    @Test void failedAndDisabledLogins() throws Exception {
        db.update("UPDATE users SET status = 0 WHERE user_id=2");
        for (int id : new int[]{1,2,4}) {
            var res = mvc.perform(post("/login").with(csrf()).param("email",id+"@example.test")
                    .param("password",id==1 ? "wrong" : "test-only")).andReturn().getResponse();
            assertEquals("/login?error", res.getRedirectedUrl());
        }
        assertEquals(3,db.queryForObject("SELECT COUNT(*) FROM audit_logs WHERE action='LOGIN_FAILED'",Integer.class));
    }

    @Test void permissions() throws Exception {
        for (int id=1; id<=3; id++) {
            var session = login(id);
            for (String base : new String[]{"/products","/categories"}) {
                assertEquals(200,mvc.perform(get(base).session(session)).andReturn().getResponse().getStatus());
                for (String action : new String[]{"/add","/edit"}) {
                    assertEquals(id==1 ? 200 : 403,mvc.perform(get(base+action).session(session)).andReturn().getResponse().getStatus());
                }
                for (String action : new String[]{"/save","/deactivate","/restore"}) {
                    assertEquals(id==1 ? 200 : 403,mvc.perform(post(base+action).session(session).with(csrf())).andReturn().getResponse().getStatus());
                }
            }
            assertEquals(403,mvc.perform(get("/unlisted").session(session)).andReturn().getResponse().getStatus());
        }
    }

    @Test void csrfLogoutAndAudit() throws Exception {
        assertEquals(403,mvc.perform(post("/login")).andReturn().getResponse().getStatus());
        var session = login(1);
        assertNotNull(db.queryForObject("SELECT last_login FROM users WHERE user_id=1",java.sql.Timestamp.class));
        assertEquals(403,mvc.perform(post("/products/save").session(session)).andReturn().getResponse().getStatus());
        assertEquals(403,mvc.perform(post("/logout").session(session)).andReturn().getResponse().getStatus());
        assertEquals("/login?logout",mvc.perform(post("/logout").session(session).with(csrf())).andReturn().getResponse().getRedirectedUrl());
        assertTrue(session.isInvalid());
        assertEquals(java.util.List.of("LOGIN","LOGOUT"), db.queryForList("SELECT action FROM audit_logs ORDER BY action",String.class));
    }

    @Test void ownerOnlyRoutes() throws Exception {
        for (int id : new int[]{2,3}) {
            var session = login(id);
            for (String url : new String[]{"","/add","/edit","/reset","/history"})
                assertEquals(403,mvc.perform(get("/users"+url).session(session)).andReturn().getResponse().getStatus());
            for (String url : new String[]{"/save","/status","/reset"})
                assertEquals(403,mvc.perform(post("/users"+url).session(session).with(csrf())).andReturn().getResponse().getStatus());
        }
        var owner = login(1);
        assertEquals(403,mvc.perform(post("/users/status").session(owner)).andReturn().getResponse().getStatus());
        mvc.perform(post("/users/status").session(owner).with(csrf()).param("id","1").param("active","false"));
        mvc.perform(post("/users/save").session(owner).with(csrf()).param("id","1").param("role","EMPLOYEE")
                .param("email","1@example.test").param("name","Test"));
        assertEquals(1,db.queryForObject("SELECT COUNT(*) FROM users WHERE user_id=1 AND status=1 AND role_id=1",Integer.class));
    }

    @Test void accountLifecycle() throws Exception {
        var owner = login(1);
        String pass = "a test password only";
        var created = mvc.perform(post("/users/save").session(owner).with(csrf()).param("id","0")
                .param("name","Sam").param("email","sam@example.test").param("role","EMPLOYEE")
                .param("password",pass).param("confirm",pass)).andReturn();
        assertEquals("/users",created.getResponse().getRedirectedUrl());
        assertTrue(new BCryptPasswordEncoder().matches(pass, db.queryForObject("SELECT password_hash FROM users WHERE full_name='Sam'",String.class)));
        var list = mvc.perform(get("/users").session(owner).param("q","sam").param("role","EMPLOYEE")
                .param("state","active").param("page","99")).andReturn();
        var result = (com.erp.dto.PageResultDTO<?>)list.getModelAndView().getModel().get("result");
        assertEquals(1,result.getTotalElements());
        assertEquals(1,result.getPage());
        assertFalse(result.getContent().toString().toLowerCase().contains("password"));
        var employee = login(2);
        mvc.perform(post("/users/reset").session(owner).with(csrf()).param("id","2").param("password",pass).param("confirm",pass));
        mvc.perform(get("/products").session(employee));
        assertTrue(employee.isInvalid());
        mvc.perform(post("/users/save").session(owner).with(csrf()).param("id","2").param("name","Edited")
                .param("email","2@example.test").param("role","ACCOUNTANT"));
        assertEquals(3,db.queryForObject("SELECT role_id FROM users WHERE user_id=2",Integer.class));
        for (boolean active : new boolean[]{false,true}) {
            mvc.perform(post("/users/status").session(owner).with(csrf()).param("id","2").param("active",String.valueOf(active)));
            assertEquals(active, db.queryForObject("SELECT status FROM users WHERE user_id=2",Boolean.class));
        }
        assertEquals(5,db.queryForObject("SELECT COUNT(*) FROM audit_logs WHERE module_name='USERS'",Integer.class));
        var history = mvc.perform(get("/users/history").session(owner).param("id","2")).andReturn();
        assertEquals(1,((java.util.List<?>)history.getModelAndView().getModel().get("events")).size());
    }

    @Test void invalidChangesAndPaging() throws Exception {
        var owner = login(1);
        for (String role : new String[]{"EMPLOYEE","UNKNOWN"}) {
            var response = mvc.perform(post("/users/save").with(csrf()).session(owner)
                    .param("id","0").param("name","Other").param("role",role).param("email","2@example.test")
                    .param("password","test password for validation").param("confirm","test password for validation")).andReturn();
            assertTrue(response.getModelAndView().getModel().containsKey("error"));
        }
        var rejected = mvc.perform(post("/users/reset").with(csrf()).session(owner).param("id","2")
                .param("password","short").param("confirm","short")).andReturn();
        assertTrue(rejected.getModelAndView().getModel().containsKey("error"));
        for (int i=0;i<10;i++)
            db.update("INSERT INTO users(full_name,email,status,role_id) VALUES('Example',?,0,2)", "example"+i+"@example.test");
        var users = context.getBean(com.erp.service.UserAdminService.class);
        var second = users.list("", "", "", 2);
        assertEquals(3, second.getContent().size());
        assertTrue(second.isHasPrevious());
        assertEquals(10,users.list("", "EMPLOYEE", "inactive", 1).getTotalElements());
    }

    @Test void roleChangeRevokesSession() throws Exception {
        var session = login(1);
        db.update("UPDATE users SET role_id=2 WHERE user_id=1");
        assertEquals("/login",mvc.perform(get("/products").session(session)).andReturn().getResponse().getRedirectedUrl());
        assertTrue(session.isInvalid());
    }
}
