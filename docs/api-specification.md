# Getepay Service API Specification

## Base Information
- **Service Name**: Getepay Webservice
- **Version**: 1.0.0
- **Base URL**: `http://localhost:8080` (configurable)
- **Content-Type**: `application/json`

## Authentication & Security
- AES/CBC/PKCS5 encryption for request/response data
- Hex encoding for encrypted payloads
- Merchant-specific encryption keys

## Common Response Structure
```json
{
  "status": "SUCCESS|FAILURE",
  "message": "Descriptive message",
  "mid": "Merchant ID",
  "terminalId": "Terminal identifier",
  "response": {
  }
}
```

## Endpoints

### 1. Health Check
**GET** `/health-check`

**Description**: System health monitoring endpoint

**Response**:
```json
{
  "status": "UP",
  "timestamp": "2025-08-29T10:00:00Z"
}
```

### 2. Payment Initiation
**POST** `/pay`

**Description**: Initiates a new payment transaction

**Request Body**:
```json
{
  "amount": "100.00",
  "merchantTransactionId": "unique_merchant_txn_id",
  "communicationFlag": "0"
}
```

**Parameters**:
- `amount` (string, required): Payment amount in decimal format
- `merchantTransactionId` (string, required): Unique merchant transaction identifier
- `communicationFlag` (string, required): "0" for primary flow, "1" for v2 flow

**Success Response**:
```json
{
  "status": "SUCCESS",
  "message": "Payment link successfully created.",
  "mid": "108",
  "terminalId": "Getepay.merchant61062@icici",
  "response": {
    "paymentId": "generated_payment_id",
    "paymentUrl": "https://payment.gateway.url",
    "qr": "base64_qr_code",
    "token": "payment_token",
    "qrPath": "qr_image_path",
    "qrIntent": "upi_intent_url"
  }
}
```

**Error Response**:
```json
{
  "status": "FAILURE",
  "message": "Error description",
  "mid": "108",
  "terminalId": "terminal_id"
}
```

### 3. Refund Processing
**POST** `/refund`

**Description**: Processes refund for a payment transaction

**Request Body**:
```json
{
  "paymentId": "merchant_transaction_id",
  "refundRefNo": "unique_refund_reference",
  "amount": "50.00",
  "description": "Refund processed"
}
```

**Parameters**:
- `paymentId` (string, required): Original merchant transaction ID
- `refundRefNo` (string, required): Unique refund reference number
- `amount` (string, required): Refund amount
- `description` (string, optional): Refund description

**Success Response**:
```json
{
  "status": "SUCCESS",
  "message": "Refund processed successfully",
  "response": {
    "refundId": "refund_transaction_id",
    "status": "PROCESSED",
    "amount": "50.00"
  }
}
```

### 4. Common Refund
**POST** `/refund/common`

**Description**: Alternative refund endpoint with common processing

### 5. Transaction Requery
**POST** `/requery/pending`

**Description**: Queries the status of pending transactions

**Request Body**:
```json
{
  "merchantTransactionId": "transaction_id_to_query"
}
```

**Response**:
```json
{
  "status": "SUCCESS",
  "response": {
    "transactionId": "merchant_transaction_id",
    "paymentStatus": "SUCCESS|FAILURE|PENDING",
    "amount": "100.00",
    "timestamp": "2025-08-29T10:00:00Z"
  }
}
```

### 6. Payment Callback
**POST** `/callback/payment`

**Description**: Receives payment status callbacks from payment gateway

**Note**: This endpoint is called by the payment gateway, not by merchant applications.

## Error Codes
- **400**: Bad Request - Invalid input parameters
- **401**: Unauthorized - Authentication failure
- **404**: Not Found - Resource not found
- **500**: Internal Server Error - System error

## Request/Response Encryption
All sensitive data in requests and responses is encrypted using AES/CBC/PKCS5:
1. Plaintext JSON is encrypted using merchant-specific keys
2. Encrypted data is hex-encoded
3. Hex string is sent in the `req` field for requests
4. Response `res` field contains hex-encoded encrypted response

## Rate Limiting
- Standard rate limiting applies to all endpoints
- Specific limits may be configured per merchant

## Testing
Use the provided test data and encryption keys for integration testing in sandbox environment.

## Support
For technical support and integration assistance, contact the Getepay technical team.
