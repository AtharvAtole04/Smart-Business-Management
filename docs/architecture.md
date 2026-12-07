# Architecture Overview — SmartBusinessManagement

## 1. Architectural Style
- **Architecture:** Modular Monolithic MVC (non-Spring Boot)
- **Runtime:** Java 17 + Jakarta EE 10 (Apache Tomcat 10.1)
- **Frameworks:** Spring Framework 6.x (`spring-webmvc`, `spring-context`, `spring-orm`, `spring-jdbc`, `spring-tx`), Hibernate ORM 6.x, Jakarta Persistence 3.1
- **Presentation:** JSP, JSTL 3.0, Expression Language (EL), HTML5, CSS3, Bootstrap, JavaScript

## 2. Layered Design
1. **Presentation Layer (`WEB-INF/views/**`, `assets/**`, `WEB-INF/tags/**`)**
   - Protected JSP views stored under `WEB-INF/views/` so direct browser URL access is blocked.
   - Rendered via Spring MVC `InternalResourceViewResolver`.
2. **Web / Request Layer (`com.erp.controller.*`, `com.erp.servlet`, `com.erp.filter`, `com.erp.interceptor`, `com.erp.listener`)**
   - **Spring MVC Controllers:** Primary request-handling entry points per business module.
   - **Standalone Servlets:** Reserved only for selected independent endpoints (e.g., binary exports/downloads or specialized callbacks).
   - **Servlet Filters:** Request-level character encoding, security/session checks, and cross-cutting HTTP handling.
   - **Spring Interceptors:** Controller-level cross-cutting concerns (role checks, navigation context, audit hooks).
   - **Servlet Listeners:** Application startup/shutdown and `HttpSession` lifecycle tracking.
3. **Service Layer (`com.erp.service`, `com.erp.service.impl`)**
   - Contains all business logic, workflow orchestration, validations, and Spring-managed `@Transactional` boundaries.
4. **Data Access Layer (`com.erp.dao`, `com.erp.dao.hibernate`, `com.erp.dao.jdbc`)**
   - **Hibernate/JPA DAOs:** Entity persistence and standard CRUD operations.
   - **Spring `JdbcTemplate` / JDBC DAOs:** Selected reporting, dashboard KPIs, and aggregation queries.
   - Both share the same HikariCP `DataSource` and Spring transaction boundary.
   - Avoid duplicating the same CRUD operation in both Hibernate and JDBC.
5. **Domain & Support Layers (`com.erp.entity`, `com.erp.model`, `com.erp.dto`, `com.erp.validation`, `com.erp.exception`, `com.erp.constants`, `com.erp.enums`, `com.erp.util`)**
   - Strictly separates JPA entities from view/form models and DTOs.
