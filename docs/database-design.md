# Database Design Overview — `smart_business_db`

## 1. Database Policy
- **Engine:** MySQL 8
- **Target Schema:** `smart_business_db` (existing database; preserve structure)
- **Hibernate Mode:** Always configure `hibernate.hbm2ddl.auto=validate`. Never use `create`, `create-drop`, or `update`.
- **Migrations:** Incremental SQL changes will be tracked under `database/migrations/`.

## 2. Planned Tables (23 Tables)

### Security & Governance
- `roles`
- `users`
- `audit_logs`

### Human Resources & Operations
- `employees`
- `attendance`
- `daily_reports`
- `tasks`

### Inventory & Catalog
- `categories`
- `products`
- `stock_movements`

### Sales & Customers
- `customers`
- `sales`
- `sale_items`
- `sale_payments`

### Purchasing & Suppliers
- `suppliers`
- `purchases`
- `purchase_items`
- `purchase_payments`

### Finance & Accounting
- `expense_categories`
- `expenses`
- `accounts`
- `journal_entries`
- `journal_entry_items`
