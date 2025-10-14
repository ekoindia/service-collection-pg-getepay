-- Create Tables Script for Getepay Microservice
-- File: 02_create_tables.sql
-- Purpose: Create base tables matching the existing Flyway migration structure

USE getepay_ms;

-- Master Configurations Table
-- Stores system-wide configuration parameters and feature flags
CREATE TABLE IF NOT EXISTS master_configurations (
  id INT AUTO_INCREMENT PRIMARY KEY,
  config_key VARCHAR(255) UNIQUE COMMENT 'Unique configuration key',
  value TEXT COMMENT 'Configuration value',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Record creation time',
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Record last update time',
  
  -- Indexes for performance
  INDEX idx_config_key (config_key),
  INDEX idx_created_at (created_at)
) ENGINE=InnoDB COMMENT='System configuration parameters and feature flags';

-- Payments Table
-- Stores payment transaction records (MUST match Payment.java entity exactly)
CREATE TABLE IF NOT EXISTS payments (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  payment_id VARCHAR(100) UNIQUE COMMENT 'Unique payment identifier (ekotrxnid)',
  mid VARCHAR(100) COMMENT 'Merchant ID',
  terminal_id VARCHAR(255) COMMENT 'Terminal identifier',
  amount DECIMAL(15,2) COMMENT 'Payment amount',
  currency VARCHAR(10) COMMENT 'Currency code (e.g., INR, USD)',
  status VARCHAR(50) COMMENT 'Payment status (INITIATED, SUCCESS, FAILED)',
  response_code VARCHAR(50) COMMENT 'PG response code like SUCCESS, FAILED, ERR01',
  mobile_number VARCHAR(20) COMMENT 'Initiator mobile number',
  payer_name VARCHAR(255) COMMENT 'Payer name',
  vpa VARCHAR(255) COMMENT 'Virtual Payment Address',
  beneficiary_name VARCHAR(255) COMMENT 'Beneficiary name',
  remark VARCHAR(500) COMMENT 'Payment remark or description',
  getepay_txn_id VARCHAR(100) COMMENT 'PG paymentId from gateway',
  refund_tid VARCHAR(100) COMMENT 'Refund tracking ID',
  callbackstatus VARCHAR(10) COMMENT 'Callback status flag (default 2)',
  request_payload TEXT COMMENT 'Original payment request data',
  response_payload TEXT COMMENT 'Payment response data',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Record creation time',
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Record last update time',
  
  -- Indexes for performance
  INDEX idx_payment_id (payment_id),
  INDEX idx_mid (mid),
  INDEX idx_status (status),
  INDEX idx_created_at (created_at),
  INDEX idx_amount (amount),
  INDEX idx_getepay_txn_id (getepay_txn_id),
  INDEX idx_response_code (response_code)
) ENGINE=InnoDB COMMENT='Payment transaction records (matches Payment.java entity)';

-- Refunds Table
-- Stores refund transaction records
CREATE TABLE IF NOT EXISTS refunds (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  refund_id VARCHAR(100) UNIQUE COMMENT 'Unique refund identifier',
  payment_id VARCHAR(100) COMMENT 'Reference to original payment',
  amount DECIMAL(15,2) COMMENT 'Refund amount',
  status VARCHAR(50) COMMENT 'Refund status (PENDING, SUCCESS, FAILED)',
  request_payload TEXT COMMENT 'Original refund request data',
  response_payload TEXT COMMENT 'Refund response data',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Record creation time',
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Record last update time',
  
  -- Indexes for performance
  INDEX idx_refund_id (refund_id),
  INDEX idx_payment_id (payment_id),
  INDEX idx_status (status),
  INDEX idx_created_at (created_at),
  INDEX idx_amount (amount)
) ENGINE=InnoDB COMMENT='Refund transaction records';

-- API Log Table
-- Stores comprehensive API request/response logging (MUST match ApiLog.java entity exactly)
CREATE TABLE IF NOT EXISTS api_log (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  payment_id VARCHAR(100) COMMENT 'Associated Payment ID for traceability',
  endpoint VARCHAR(255) COMMENT 'API endpoint called',
  http_method VARCHAR(20) COMMENT 'HTTP method (GET, POST, etc.)',
  request LONGTEXT COMMENT 'Raw request payload (matches ApiLog.java field name)',
  response LONGTEXT COMMENT 'Raw response payload (matches ApiLog.java field name)',
  request_payload LONGTEXT COMMENT 'Request body/parameters (V1__init.sql compatibility)',
  response_payload LONGTEXT COMMENT 'Response data (V1__init.sql compatibility)',
  response_status INT COMMENT 'HTTP response status code',
  type VARCHAR(50) COMMENT 'Log type/category',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Request timestamp',
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Record last update time',
  
  -- Indexes for performance
  INDEX idx_payment_id (payment_id),
  INDEX idx_endpoint (endpoint),
  INDEX idx_http_method (http_method),
  INDEX idx_response_status (response_status),
  INDEX idx_type (type),
  INDEX idx_created_at (created_at)
) ENGINE=InnoDB COMMENT='API request/response audit log (matches ApiLog.java + V1__init.sql)';

-- Webhook Log Table
-- Stores webhook delivery attempt logging
CREATE TABLE IF NOT EXISTS webhook_log (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  url VARCHAR(1024) COMMENT 'Webhook destination URL',
  payload LONGTEXT COMMENT 'Webhook payload sent',
  response_status INT COMMENT 'HTTP response status',
  response_body LONGTEXT COMMENT 'Response received from webhook',
  status VARCHAR(50) COMMENT 'Delivery status (PENDING, SUCCESS, FAILED)',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Webhook attempt timestamp',
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Record last update time',
  
  -- Indexes for performance
  INDEX idx_url (url(255)),
  INDEX idx_response_status (response_status),
  INDEX idx_status (status),
  INDEX idx_created_at (created_at)
) ENGINE=InnoDB COMMENT='Webhook delivery attempt logs';

-- Response Code Table
-- Stores response code mappings (MUST match ResponseCode.java entity exactly)
CREATE TABLE IF NOT EXISTS response_code (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  code VARCHAR(50) NOT NULL COMMENT 'Raw gateway code like SUCCESS, FAILED, ERR01',
  description VARCHAR(255) COMMENT 'Human readable description',
  mapped_status INT NOT NULL COMMENT 'Internal numeric mapping for status',
  createdAt DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Record creation time (matches entity field name)',
  
  -- Indexes for performance
  INDEX idx_code (code),
  INDEX idx_mapped_status (mapped_status),
  INDEX idx_created_at (createdAt)
) ENGINE=InnoDB COMMENT='Response code mappings (matches ResponseCode.java entity)';

-- Display confirmation message
SELECT 'Core tables created successfully based on V1__init.sql structure' as Status;

-- Show created tables with row counts
SELECT 
  TABLE_NAME,
  ENGINE,
  TABLE_COMMENT,
  TABLE_ROWS
FROM INFORMATION_SCHEMA.TABLES 
WHERE TABLE_SCHEMA = 'getepay_ms'
ORDER BY TABLE_NAME;
