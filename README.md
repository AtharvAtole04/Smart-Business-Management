# SmartBusinessManagement (Smart Business Management System - ERP)

Modular Monolithic Java EE / Jakarta EE 10 Enterprise Resource Planning (ERP) project skeleton built with **Java 17**, **Spring Framework 6.x**, **Hibernate ORM 6.x**, **Jakarta Servlets / JSP / JSTL**, and **MySQL 8** for **Apache Tomcat 10.1**.

> **Status:** Product and category management now require sign-in. Spring Security 6.5 handles email/password authentication, role checks, CSRF protection and logout.

## Sign in for the first time

1. Check the local database settings in `src/main/resources/application.properties`. The existing MySQL schema must include users, roles and audit_logs. The OWNER role must already exist.
2. Run `mvn package` with Java 17, or use Eclipse **Run As → Maven build** with goal `package`. This runs the database connection test and builds the WAR.
3. From PowerShell in the SmartBusinessManagement folder run `.\create-owner.cmd`. Enter the owner name, email and a unique password of at least 15 characters up to 72 UTF-8 bytes. The console hides the password. Setup reads the built configuration, hashes the password using BCrypt and only inserts into an empty users table. It cannot reset existing accounts.
4. Refresh the Maven project in Eclipse and redeploy on Tomcat 10.1. Open `/SmartBusinessManagement/login` under your server URL. Use the deployed context name if it differs.

## User management

Sign in as an owner and select **Users** in the navigation bar. The directory at `/users` shows 10 accounts per page. Search by name or email, filter by role or status, and use **History** for the latest 50 authentication events per account.

**Add user** creates an active account. Choose EMPLOYEE or ACCOUNTANT for read-only inventory access. Assign OWNER only to people who should be able to manage other accounts. Owners can update their own name and phone, but cannot change their own email, role or status.

**Reset password** replaces the password immediately. Share a new password privately. No email is sent. Sessions using the old password are rejected on their next protected request. Account changes are recorded in `audit_logs` with the acting owner in `user_id` and the affected account in `record_id`.

## Inventory permissions

| Role | Browse, search and view inventory | Add, edit, deactivate and restore |
| --- | --- | --- |
| OWNER | Yes | Yes |
| ACCOUNTANT | Yes | No |
| EMPLOYEE | Yes | No |

Read access includes purchase prices and inventory totals. Unlisted routes are denied by default. Update SecurityConfig and SecurityTest when adding modules. The JSP menu hides owner controls, and the server independently checks access. Every POST requires a CSRF token. Spring form tags include it automatically. Plain HTML forms include it explicitly.

The existing web.xml sets a 30-minute idle timeout. Disabling an account or changing its role invalidates its session on the next protected request. Login, failed login and logout events go to audit_logs. Successful login updates users.last_login. If audit storage fails, the application logs a warning.

Keep the WAR private because it can contain local database settings. Use HTTPS and configure secure session cookies and login rate limiting before exposing the application publicly.

---

## Technology Stack

- **Presentation:** HTML5, CSS3, Bootstrap, JavaScript, JSP, JSTL 3.0, Expression Language (EL)
- **Web & Core:** Java 17, Jakarta Servlets 6.0, Servlet Filters & Listeners, `HttpSession`, Spring Core, Spring Context, Spring Web MVC 6.x
- **Persistence & Transactions:** Hibernate ORM 6.x, Jakarta Persistence (JPA 3.1), Spring ORM, Spring JDBC, Spring TX, HikariCP
- **Validation & Security:** Jakarta Bean Validation 3.0, Hibernate Validator 8.x, Spring Security BCrypt
- **Database:** MySQL 8 (`smart_business_db`)
- **Logging & Testing:** SLF4J 2.x, Logback 1.5.x, JUnit 5
- **Build & Runtime:** Maven (WAR packaging), Apache Tomcat 10.1, Eclipse IDE

---

## Package Responsibilities (`src/main/java/com/erp`)

| Package | Responsibility |
| :--- | :--- |
| `com.erp.config` | Java-based Spring configuration classes (complementing XML context files if needed for Web/MVC/Persistence setup). |
| `com.erp.controller` | Root package for Spring MVC `@Controller` classes handling HTTP requests and returning view names or responses. |
| `com.erp.controller.auth` | Login, logout, session management, and password/account entry controllers. |
| `com.erp.controller.dashboard` | Role-based management dashboard and KPI summary controllers. |
| `com.erp.controller.inventory` | Product catalog, categories, stock adjustments, and stock movement controllers. |
| `com.erp.controller.sales` | Sales orders, invoicing, and customer payment recording controllers. |
| `com.erp.controller.purchase` | Purchase requests/orders, goods receipt, and supplier payment controllers. |
| `com.erp.controller.customer` | Customer directory and customer history controllers. |
| `com.erp.controller.supplier` | Supplier/vendor directory and supplier profile controllers. |
| `com.erp.controller.employee` | Employee profiles, attendance, daily reports, and task assignment controllers. |
| `com.erp.controller.finance` | Expenses, expense categories, chart of accounts, and journal entry controllers. |
| `com.erp.controller.report` | Operational and financial reporting controllers backed by JDBC aggregation queries. |
| `com.erp.servlet` | Standalone Jakarta `HttpServlet` components reserved for specialized non-MVC endpoints (e.g., file/report exports). |
| `com.erp.entity` | Jakarta Persistence (`@Entity`) classes mapped directly to the existing `smart_business_db` tables. |
| `com.erp.model` | View-bound form backing objects and internal domain helper models separate from persistence entities. |
| `com.erp.dto` | Data Transfer Objects used for cross-layer data exchange, reporting projections, and summary views. |
| `com.erp.dao` | Data Access Object interfaces defining persistence contracts per module/entity. |
| `com.erp.dao.hibernate` | Hibernate/JPA DAO implementations for entity persistence and standard CRUD operations. |
| `com.erp.dao.jdbc` | Spring `JdbcTemplate` / JDBC DAO implementations for read-heavy reporting and aggregation queries. |
| `com.erp.service` | Service layer interfaces defining business operations and workflow contracts. |
| `com.erp.service.impl` | Service implementations containing business logic, cross-department workflows, and `@Transactional` boundaries. |
| `com.erp.filter` | Jakarta Servlet `Filter` components for request-level character encoding, session validation, and security headers. |
| `com.erp.interceptor` | Spring MVC `HandlerInterceptor` components for controller-level cross-cutting concerns (role checks, audit context). |
| `com.erp.listener` | Jakarta Servlet lifecycle listeners (`ServletContextListener`, `HttpSessionListener`) for startup/session tracking. |
| `com.erp.exception` | Custom checked/unchecked business and persistence exceptions plus global exception handling classes. |
| `com.erp.validation` | Custom Jakarta Bean Validation constraints, validators, and Spring `Validator` implementations. |
| `com.erp.constants` | Application-wide constants (session keys, route paths, default values, format patterns). |
| `com.erp.enums` | Domain enumerations (user roles, payment statuses, stock movement types, task statuses, account types). |
| `com.erp.util` | Reusable stateless helper utilities (date/currency formatting, BCrypt helpers, pagination helpers). |

---

## Configuration & Directory Guide

- `src/main/resources/application.properties.example`: Environment template for database, HikariCP, and Hibernate settings. Copy to `application.properties` (ignored by Git) before running locally.
- `src/main/resources/spring/`: Placeholder Spring XML contexts (`applicationContext.xml`, `persistence-context.xml`, `transaction-context.xml`).
- `src/main/webapp/WEB-INF/views/`: Protected JSP views resolved by Spring MVC `InternalResourceViewResolver`.
- `src/main/webapp/WEB-INF/tags/`: Reusable custom JSP tag files.
- `src/main/webapp/assets/`: Public static assets (`css/`, `js/`, `images/`, `vendor/`).
- `database/`: Schema reference (`schema.sql`), seed placeholder (`seed.sql`), and incremental migrations (`migrations/`).
- `docs/`: Architecture, database design, and module planning documentation.

---

## Database Safety Rule

The MySQL 8 database `smart_business_db` (23 planned tables) must be preserved. Hibernate must always be configured with:

```properties
hibernate.hbm2ddl.auto=validate
```

Never use `create`, `create-drop`, or `update`.
