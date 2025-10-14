package in.getepay.util;

public class ConfigurationConstant {

    private ConfigurationConstant() {}

    // === JSON FIELD KEYS ===
    public static final String FIELD_PAYMENT_ID = "paymentId";
    public static final String FIELD_STATUS = "status";
    public static final String FIELD_REFUND_TID = "refundTid";

    // === CALLBACK ENDPOINTS ===
    public static final String CALLBACK_BASE = "/callback";
    public static final String CALLBACK_PAYMENT = "/payment";

    // === PAY ENDPOINTS ===
    public static final String PAY_BASE = "/pay";

    // === REFUND ENDPOINTS ===
    public static final String REFUND_BASE = "/refund";
    public static final String REFUND_COMMON = "/common";

    // === DEFAULT RESPONSES ===
    public static final String RESPONSE_OK = "{\"ok\":true}";

    // === ERROR MESSAGES ===
    public static final String ERR_PROCESSING_REQUEST = "Error processing request: ";


    // === JSON FIELD KEYS ===
    public static final String FIELD_REFUND_REFNO = "refundRefNo";
    public static final String FIELD_AMOUNT       = "amount";
    public static final String FIELD_DESCRIPTION  = "description";
    public static final String FIELD_MESSAGE      = "message";

    // === STATUS CODES ===
    public static final String STATUS_FAILED = "FAILED";
    public static final String STATUS_REFUND_PENDING = "5";

    // === REQUERY ENDPOINTS ===
    public static final String REQUERY_BASE   = "/requery";
    public static final String REQUERY_PENDING = "/pending";

    // === ERROR MESSAGES ===
    public static final String ERR_REFUND_PROCESSING  = "Error processing refund";
    public static final String ERR_REFUND_COMMON      = "Error processing refund (common)";

    // === LOG MESSAGES ===
    public static final String MSG_CONFIG_ERROR = "Service configuration error";
    public static final String MSG_EMPTY_GATEWAY_RESP = "Empty response from payment gateway";
    public static final String MSG_PAYMENT_ERROR = "Payment processing error: ";

    // === Payment Constants ===
    public static final String RESPONSE_CODE_INIT = "INIT";
    public static final String RESPONSE_CODE_PENDING = "PENDING";

    // Callback status
    public static final Integer CALLBACK_STATUS_DEFAULT = 2;

    // Default values
    public static final String DEFAULT_AMOUNT = "0.00";
    public static final String DEFAULT_CURRENCY = "INR";
    public static final String DEFAULT_PAYMENT_MODE = "ALL";
    public static final String DEFAULT_TXN_TYPE = "single";
    public static final String DEFAULT_PRODUCT_TYPE = "IPG";

    // Refund statuses
    public static final String REFUND_INITIATED = "REFUND_INITIATED";
    public static final String REFUND_SUCCESS = "REFUNDED";
    public static final String REFUND_FAILED = "REFUND_FAILED";

    // Response values
    public static final String RESPONSE_SUCCESS = "SUCCESS";
    public static final String RESPONSE_FAILED = "FAILED";
    public static final String RESPONSE_PENDING = "PENDING";

    // Error messages
    public static final String MSG_REFUND_NOT_FOUND = "Payment not found for paymentId or getepayTxnId";
    public static final String MSG_MISSING_TXN_ID = "Missing getepay transaction id (transactionId). Cannot call refund.";
    public static final String MSG_REFUND_DUPLICATE = "Refund already initiated/completed for this payment";
    public static final String MSG_HTTP_ERROR = "HTTP error: ";
    public static final String MSG_PARSE_ERROR = "Decrypt/parse error: ";


    // Endpoint names
    public static final String REQUERY_ENDPOINT = "/requery";

    // Fields
    public static final String FIELD_MID = "mid";
    public static final String FIELD_TERMINAL_ID = "terminalId";
    public static final String FIELD_REQ = "req";
    public static final String FIELD_RESPONSE = "response";
    public static final String FIELD_TXN_STATUS = "txnStatus";
    public static final String FIELD_REFUND_STATUS = "refundStatus";

    // Messages
    public static final String MSG_REQUERY_UNABLE_FETCH = "Unable to fetch";
    public static final String MSG_REFUND_PREFIX = "Refund: ";

    // Status
    public static final int STATUS_PENDING = 3;


    // Webhook
    public static final String WEBHOOK_ENDPOINT = "WEBHOOK";


    // Responses
    public static final String RESPONSE_NO_BODY = "NO_RESPONSE";
    public static final String RESPONSE_ERROR_PREFIX = "ERROR: ";
    public static final int RESPONSE_STATUS_ERROR = 500;

    // === REQUERY ENDPOINTS ===
    public static final String HEALTH_CHECK_BASE  = "/_health/pulse";


}
