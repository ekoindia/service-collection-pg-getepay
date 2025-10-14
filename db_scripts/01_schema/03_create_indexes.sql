-- Create Indexes Script for Getepay Microservice
-- File: 03_create_indexes.sql
-- Purpose: Create additional performance indexes for optimal query execution
-- Note: Basic indexes are already created in 02_create_tables.sql; these are additional composite indexes

USE getepay_ms;

-- =============================================
-- PAYMENTS TABLE - Additional Composite Indexes
-- =============================================

-- Composite index for status and date queries (common for dashboards)
ALTER TABLE payments 
    ADD INDEX IF NOT EXISTS idx_status_created_date (status, created_at),
    ADD INDEX IF NOT EXISTS idx_mid_status (mid, status),
    ADD INDEX IF NOT EXISTS idx_status_amount (status, amount);

-- Index for payment reconciliation queries
ALTER TABLE payments 
    ADD INDEX IF NOT EXISTS idx_terminal_created (terminal_id, created_at),
    ADD INDEX IF NOT EXISTS idx_currency_amount (currency, amount);

-- =============================================
-- REFUNDS TABLE - Additional Composite Indexes
-- =============================================

-- Composite index for refund analysis and reporting
ALTER TABLE refunds 
    ADD INDEX IF NOT EXISTS idx_status_created_date (status, created_at),
    ADD INDEX IF NOT EXISTS idx_payment_status (payment_id, status),
    ADD INDEX IF NOT EXISTS idx_status_amount (status, amount);

-- Index for refund reconciliation
ALTER TABLE refunds 
    ADD INDEX IF NOT EXISTS idx_created_amount (created_at, amount);

-- =============================================
-- API_LOG TABLE - Additional Composite Indexes
-- =============================================

-- Composite indexes for API monitoring and debugging
ALTER TABLE api_log 
    ADD INDEX IF NOT EXISTS idx_endpoint_status (endpoint, response_status),
    ADD INDEX IF NOT EXISTS idx_method_status (http_method, response_status),
    ADD INDEX IF NOT EXISTS idx_type_created (type, created_at);

-- Index for error analysis
ALTER TABLE api_log 
    ADD INDEX IF NOT EXISTS idx_status_created (response_status, created_at),
    ADD INDEX IF NOT EXISTS idx_endpoint_method (endpoint, http_method);

-- =============================================
-- WEBHOOK_LOG TABLE - Additional Composite Indexes
-- =============================================

-- Composite indexes for webhook delivery monitoring
ALTER TABLE webhook_log 
    ADD INDEX IF NOT EXISTS idx_status_created_date (status, created_at),
    ADD INDEX IF NOT EXISTS idx_response_status_created (response_status, created_at),
    ADD INDEX IF NOT EXISTS idx_url_status (url(100), status);

-- Index for webhook retry logic
ALTER TABLE webhook_log 
    ADD INDEX IF NOT EXISTS idx_status_response (status, response_status);

-- =============================================
-- MASTER_CONFIGURATIONS TABLE - Additional Indexes
-- =============================================

-- Since this table already has good basic indexes, add composite for config management
ALTER TABLE master_configurations 
    ADD INDEX IF NOT EXISTS idx_key_updated (config_key, updated_at);

-- =============================================
-- FULL-TEXT SEARCH INDEXES (Optional)
-- =============================================

-- Uncomment these if you need full-text search capabilities
-- These can be resource-intensive, so enable only if needed

-- Full-text search on payment request/response payloads
-- ALTER TABLE payments ADD FULLTEXT(request_payload, response_payload);

-- Full-text search on refund request/response payloads  
-- ALTER TABLE refunds ADD FULLTEXT(request_payload, response_payload);

-- Full-text search on API log payloads
-- ALTER TABLE api_log ADD FULLTEXT(request_payload, response_payload);

-- Full-text search on webhook payloads
-- ALTER TABLE webhook_log ADD FULLTEXT(payload, response_body);

-- =============================================
-- RESPONSE_CODE TABLE - Additional Indexes
-- =============================================

-- Composite indexes for response code lookups
ALTER TABLE response_code 
    ADD INDEX IF NOT EXISTS idx_code_mapped (code, mapped_status),
    ADD INDEX IF NOT EXISTS idx_mapped_created (mapped_status, createdAt);

-- =============================================
-- VERIFICATION AND CONFIRMATION
-- =============================================

-- Display confirmation message
SELECT 'Additional performance indexes created successfully for actual table structure' as Status;

-- Show all indexes for verification (excluding primary keys)
SELECT 
    TABLE_NAME,
    INDEX_NAME,
    COLUMN_NAME,
    SEQ_IN_INDEX,
    INDEX_TYPE
FROM INFORMATION_SCHEMA.STATISTICS 
WHERE TABLE_SCHEMA = 'getepay_ms' 
    AND TABLE_NAME IN ('master_configurations', 'payments', 'refunds', 'api_log', 'webhook_log', 'response_code')
    AND INDEX_NAME != 'PRIMARY'
ORDER BY TABLE_NAME, INDEX_NAME, SEQ_IN_INDEX;

-- Display index summary by table
SELECT 
    TABLE_NAME,
    COUNT(DISTINCT INDEX_NAME) as Total_Indexes,
    COUNT(CASE WHEN INDEX_NAME LIKE 'idx_%' THEN 1 END) as Custom_Indexes
FROM INFORMATION_SCHEMA.STATISTICS 
WHERE TABLE_SCHEMA = 'getepay_ms' 
    AND TABLE_NAME IN ('master_configurations', 'payments', 'refunds', 'api_log', 'webhook_log', 'response_code')
    AND INDEX_NAME != 'PRIMARY'
GROUP BY TABLE_NAME
ORDER BY TABLE_NAME;
