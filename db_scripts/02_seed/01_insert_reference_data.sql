-- Insert Reference Data Script for Getepay Microservice
-- File: 01_insert_reference_data.sql
-- Purpose: Insert response code mappings for payment gateway responses (matches ResponseCode.java entity)

USE getepay_ms;

-- =============================================
-- PAYMENT GATEWAY RESPONSE CODES
-- =============================================

-- Success response codes
INSERT INTO response_code (code, description, mapped_status) VALUES
    ('SUCCESS', 'Payment completed successfully', 1),
    ('COMPLETED', 'Transaction completed', 1),
    ('PAID', 'Payment successful', 1)
ON DUPLICATE KEY UPDATE 
    description = VALUES(description),
    mapped_status = VALUES(mapped_status);

-- Failure response codes
INSERT INTO response_code (code, description, mapped_status) VALUES
    ('FAILED', 'Payment failed', 0),
    ('DECLINED', 'Payment declined by bank', 0),
    ('REJECTED', 'Payment rejected', 0),
    ('TIMEOUT', 'Payment timeout', 0),
    ('CANCELLED', 'Payment cancelled by user', 0)
ON DUPLICATE KEY UPDATE 
    description = VALUES(description),
    mapped_status = VALUES(mapped_status);

-- Pending/Processing response codes
INSERT INTO response_code (code, description, mapped_status) VALUES
    ('PENDING', 'Payment pending', 2),
    ('PROCESSING', 'Payment in progress', 2),
    ('INITIATED', 'Payment initiated', 2),
    ('SUBMITTED', 'Payment submitted to bank', 2)
ON DUPLICATE KEY UPDATE 
    description = VALUES(description),
    mapped_status = VALUES(mapped_status);

-- Error response codes
INSERT INTO response_code (code, description, mapped_status) VALUES
    ('ERR01', 'Invalid request parameters', -1),
    ('ERR02', 'Insufficient funds', -1),
    ('ERR03', 'Invalid merchant credentials', -1),
    ('ERR04', 'System error', -1),
    ('ERR05', 'Network error', -1),
    ('ERR06', 'Invalid payment method', -1),
    ('ERR07', 'Transaction limit exceeded', -1),
    ('ERR08', 'Invalid amount', -1),
    ('ERR09', 'Duplicate transaction', -1),
    ('ERR10', 'Service unavailable', -1)
ON DUPLICATE KEY UPDATE 
    description = VALUES(description),
    mapped_status = VALUES(mapped_status);

-- Refund specific response codes
INSERT INTO response_code (code, description, mapped_status) VALUES
    ('REFUND_SUCCESS', 'Refund processed successfully', 1),
    ('REFUND_PENDING', 'Refund is pending', 2),
    ('REFUND_FAILED', 'Refund processing failed', 0),
    ('REFUND_PARTIAL', 'Partial refund processed', 1)
ON DUPLICATE KEY UPDATE 
    description = VALUES(description),
    mapped_status = VALUES(mapped_status);

-- =============================================
-- VERIFICATION AND CONFIRMATION
-- =============================================

-- Display confirmation message
SELECT 'Response codes inserted successfully (matches ResponseCode.java entity)' as Status;

-- Verify inserted response codes by status category
SELECT 
    CASE 
        WHEN mapped_status = 1 THEN 'SUCCESS'
        WHEN mapped_status = 0 THEN 'FAILED'
        WHEN mapped_status = 2 THEN 'PENDING'
        WHEN mapped_status = -1 THEN 'ERROR'
        ELSE 'UNKNOWN'
    END as Status_Category,
    COUNT(*) as Code_Count,
    GROUP_CONCAT(code ORDER BY code SEPARATOR ', ') as Response_Codes
FROM response_code 
GROUP BY mapped_status
ORDER BY mapped_status DESC;

-- Show total response codes
SELECT COUNT(*) as Total_Response_Codes FROM response_code;
    updated_at = CURRENT_TIMESTAMP;

-- HTTP status codes reference data
INSERT INTO config (config_key, config_value, description, category) VALUES
    ('HTTP_STATUS_200', '200', 'OK - Request successful', 'REFERENCE_DATA'),
    ('HTTP_STATUS_400', '400', 'Bad Request - Invalid request format', 'REFERENCE_DATA'),
    ('HTTP_STATUS_401', '401', 'Unauthorized - Authentication required', 'REFERENCE_DATA'),
    ('HTTP_STATUS_403', '403', 'Forbidden - Access denied', 'REFERENCE_DATA'),
    ('HTTP_STATUS_404', '404', 'Not Found - Resource not found', 'REFERENCE_DATA'),
    ('HTTP_STATUS_500', '500', 'Internal Server Error - Server error occurred', 'REFERENCE_DATA'),
    ('HTTP_STATUS_502', '502', 'Bad Gateway - Gateway error', 'REFERENCE_DATA'),
    ('HTTP_STATUS_503', '503', 'Service Unavailable - Service temporarily unavailable', 'REFERENCE_DATA')
ON DUPLICATE KEY UPDATE 
    config_value = VALUES(config_value),
    description = VALUES(description),
    updated_at = CURRENT_TIMESTAMP;


