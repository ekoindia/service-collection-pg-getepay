# Database Scripts for Getepay Microservice

This directory contains organized database scripts for setting up and managing the Getepay microservice database.

## 📁 Folder Structure

```
db_scripts/
├── 01_schema/
│   ├── 01_create_database.sql      # Create database and set charset
│   ├── 02_create_tables.sql        # Create core tables (master_configurations, payments, refunds, api_log, webhook_log, response_code)
│   └── 03_create_indexes.sql       # Create performance indexes
├── 02_seed/
│   └── 01_insert_reference_data.sql # Insert response codes matching ResponseCode.java entity
└── README.md                       # This documentation file
```

## 🚀 Execution Order

**IMPORTANT**: Execute scripts in the following order:

### 1. Schema Creation (`01_schema/`)
- Step 1: Create database
```bash
mysql -u root -p < 01_schema/01_create_database.sql
```
- Step 2: Create tables
```bash
mysql -u root -p < 01_schema/02_create_tables.sql
```
- Step 3: Create indexes
```bash
mysql -u root -p < 01_schema/03_create_indexes.sql
```

### 2. Data Seeding (`02_seed/`)
- Step 4: Insert reference data (response codes)
```bash
mysql -u root -p < 02_seed/01_insert_reference_data.sql
```

### 3. Application Migrations
After running the above scripts, your application's Flyway migrations (located in `src/main/resources/db/migration/`) will continue to work as expected.

## ⚠️ Production Warnings

### 🔒 Production Security Requirements:
- Review and update all configuration values in `master_configurations` table before production deployment
- Update sensitive values (keys, URLs, credentials) for production
- Enable scheduler features only when ready

## 💻 MySQL CLI Commands

### Basic Setup (Development)
```bash
mysql -u root -p -e "source 01_schema/01_create_database.sql"
mysql -u root -p -e "source 01_schema/02_create_tables.sql"
mysql -u root -p -e "source 01_schema/03_create_indexes.sql"
mysql -u root -p -e "source 02_seed/01_insert_reference_data.sql"
```

### Production Setup
```bash
mysql -u root -p -e "source 01_schema/01_create_database.sql"
mysql -u root -p -e "source 01_schema/02_create_tables.sql"
mysql -u root -p -e "source 01_schema/03_create_indexes.sql"
mysql -u root -p -e "source 02_seed/01_insert_reference_data.sql"
```

## 🔧 Script Descriptions

### Schema Scripts (`01_schema/`)

#### `01_create_database.sql`
- Creates `getepay_ms` database with UTF8MB4 charset
- Sets proper collation for international character support
- Includes safety check with `IF NOT EXISTS`

#### `02_create_tables.sql`
- **`master_configurations`**: Stores system-wide configuration parameters and feature flags
- **`payments`**: Stores payment transaction records
- **`refunds`**: Stores refund transaction records
- **`api_log`**: Logs API requests and responses
- **`webhook_log`**: Logs webhook delivery attempts
- **`response_code`**: Gateway response code mappings
- All tables use `IF NOT EXISTS` for safety and include proper indexing

#### `03_create_indexes.sql`
- Performance indexes for common query patterns on actual tables
- Composite indexes for multi-column searches
- Additional indexes for payments, refunds, api_log, webhook_log, master_configurations, and response_code tables
- Optional full-text search indexes (commented out for performance)

### Seed Scripts (`02_seed/`)

#### `01_insert_reference_data.sql`
- Payment response codes (SUCCESS, FAILED, PENDING, ERROR codes)
- Response code mappings matching ResponseCode.java entity exactly
- Uses proper INSERT...ON DUPLICATE KEY UPDATE patterns for idempotency

## 🏗️ Database Schema Overview

| Table | Purpose |
|-------|---------|
| `master_configurations` | Configuration storage |
| `payments` | Payment transaction logging |
| `refunds` | Refund transaction logging |
| `api_log` | API request/response audit |
| `webhook_log` | Webhook delivery tracking |
| `response_code` | Gateway response code mappings |

## 🔍 Verification Queries

After running the scripts, verify the setup:

```sql
USE getepay_ms;
SHOW TABLES;
DESCRIBE master_configurations;
DESCRIBE payments;
DESCRIBE refunds;
DESCRIBE api_log;
DESCRIBE webhook_log;
DESCRIBE response_code;
```

## 📝 Notes

- All scripts can be run multiple times safely (idempotency)
- Database uses UTF8MB4 for full Unicode support
- All tables include `created_at` and `updated_at` fields
- Indexes optimized for common query patterns
- Sensitive data should be updated for production use

## 🆘 Troubleshooting

- Ensure MySQL user has sufficient privileges
- Scripts handle existing database/tables with `IF NOT EXISTS`
- Run scripts in the specified order to avoid foreign key errors
- Ensure MySQL supports UTF8MB4

---

**Last Updated**: September 16, 2025
**Version**: 1.0.0
**Compatible with**: MySQL 5.7+, MariaDB 10.2+
