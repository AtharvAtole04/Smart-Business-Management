# SmartBusinessManagement (Smart Business Management System - ERP)

Modular Monolithic Java EE / Jakarta EE 10 Enterprise Resource Planning (ERP) project skeleton built with **Java 17**, **Spring Framework 6.x**, **Hibernate ORM 6.x**, **Jakarta Servlets / JSP / JSTL**, and **MySQL 8** for **Apache Tomcat 10.1**.

> **Status:** Initial project skeleton and Maven dependency structure only. Functional modules are pending architectural approval.

---

## Technology Stack

- **Presentation:** HTML5, CSS3, Bootstrap, JavaScript, JSP, JSTL 3.0, Expression Language (EL)
- **Web & Core:** Java 17, Jakarta Servlets 6.0, Servlet Filters & Listeners, `HttpSession`, Spring Core, Spring Context, Spring Web MVC 6.x
- **Persistence & Transactions:** Hibernate ORM 6.x, Jakarta Persistence (JPA 3.1), Spring ORM, Spring JDBC, Spring TX, HikariCP
- **Validation & Security:** Jakarta Bean Validation 3.0, Hibernate Validator 8.x, BCrypt (`jbcrypt`)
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
