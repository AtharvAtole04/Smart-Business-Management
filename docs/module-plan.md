# Module Plan — SmartBusinessManagement

This document outlines the planned functional modules for phased implementation after the project skeleton and Spring/Hibernate configuration are approved.

| Module | Controller Package | Views Directory | Primary Database Tables |
| :--- | :--- | :--- | :--- |
| Authentication & Session | `com.erp.controller.auth` | `WEB-INF/views/auth` | `roles`, `users`, `audit_logs` |
| Management Dashboard | `com.erp.controller.dashboard` | `WEB-INF/views/dashboard`, `owner` | Aggregated KPIs across modules |
| Inventory | `com.erp.controller.inventory` | `WEB-INF/views/inventory` | `categories`, `products`, `stock_movements` |
| Sales | `com.erp.controller.sales` | `WEB-INF/views/sales` | `sales`, `sale_items`, `sale_payments` |
| Purchases | `com.erp.controller.purchase` | `WEB-INF/views/purchases` | `purchases`, `purchase_items`, `purchase_payments` |
| Customers | `com.erp.controller.customer` | `WEB-INF/views/customers` | `customers` |
| Suppliers | `com.erp.controller.supplier` | `WEB-INF/views/suppliers` | `suppliers` |
| Employees & Tasks | `com.erp.controller.employee` | `WEB-INF/views/employee` | `employees`, `attendance`, `daily_reports`, `tasks` |
| Finance & Accounting | `com.erp.controller.finance` | `WEB-INF/views/finance`, `accountant` | `expense_categories`, `expenses`, `accounts`, `journal_entries`, `journal_entry_items` |
| Reports & Analytics | `com.erp.controller.report` | `WEB-INF/views/reports` | Cross-module reporting via `JdbcTemplate` |
