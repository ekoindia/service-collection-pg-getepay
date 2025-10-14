# Getepay Service Architecture

## Overview
Getepay Service is a Spring Boot-based payment gateway webservice that handles payment processing, refunds, and transaction management. The service provides REST APIs for payment operations and includes background schedulers for retry mechanisms and webhook processing.

## Technology Stack
- **Framework**: Spring Boot 2.7.18
- **Java Version**: 17
- **Database**: JPA/Hibernate
- **Scheduler**: Quartz Scheduler
- **Security**: AES/CBC/PKCS5 encryption
- **Build Tool**: Maven

## System Components

### 1. Application Layer
- **Main Class**: `Application.java` - Spring Boot entry point with scheduling enabled
- **Configuration**: YAML-based configuration management

### 2. Controller Layer
- **PayController**: Handles payment initiation requests
- **RefundController**: Manages refund processing
- **RequeryController**: Handles transaction status queries
- **CallbackController**: Processes payment gateway callbacks
- **HealthController**: System health monitoring

### 3. Service Layer
- **PayService**: Core payment processing logic
- **RefundService**: Refund business logic
- **RequeryService**: Transaction status query handling
- **WebhookService**: Webhook notification management
- **ResponseCodeService**: Response code management

### 4. Data Layer
- **Entities**: Payment, ApiLog, ResponseCode
- **Repositories**: JPA repositories for data access
- **Migrations**: Flyway-managed database schema

### 5. Background Processing
- **PaymentRetryScheduler**: Retries failed payments
- **WebhookRetryScheduler**: Retries failed webhook deliveries
- **RefundJob**: Handles refund reconciliation

## Data Flow

### Payment Flow
1. Client sends payment request to `/pay` endpoint
2. Request validation and AES decryption
3. Payment entity creation and persistence
4. External payment gateway integration
5. Response encryption and return to client
6. Background scheduler handles retries if needed

### Refund Flow
1. Client sends refund request to `/refund` endpoint
2. Validation against original payment
3. Refund processing with external gateway
4. Status update and response

### Callback Flow
1. Payment gateway sends callback to `/callback` endpoint
2. Callback validation and processing
3. Payment status update
4. Webhook notification to merchant (if configured)

## Security
- **Encryption**: AES/CBC/PKCS5 for request/response data
- **Configuration**: Secure configuration management
- **Validation**: Input validation and sanitization

## Configuration Management
- Feature flags for scheduler enablement:
  - `PAYMENT_RETRY_ENABLED`
  - `REFUND_RECON_ENABLED` 
  - `WEBHOOK_RETRY_ENABLED`
- Environment-specific configurations via application.yml

## Deployment Architecture
- Single JAR deployment
- Database connectivity via JPA
- External service integrations for payment processing
- Configurable scheduler intervals

## Monitoring & Logging
- Health check endpoint for system monitoring
- Comprehensive API logging
- Transaction audit trails
- Error handling and reporting
