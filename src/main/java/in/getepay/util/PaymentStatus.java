package in.getepay.util;


/**
 * Enum representing internal numeric statuses for payment lifecycle.
 * These codes must remain consistent across all services and DB.
 */

public enum PaymentStatus {
    SUCCESS(1, "Transaction Successful"),
    FAILED(2, "Transaction Failed"),
    PENDING(3, "Transaction Pending"),
    REFUND_PENDING(5, "Refund Pending"),
    REFUNDED(6, "Refunded");

    private final int code;
    private final String description;

    PaymentStatus(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Utility method to resolve enum from numeric code.
     */
    public static PaymentStatus fromCode(int code) {
        for (PaymentStatus ps : values()) {
            if (ps.code == code) return ps;
        }
        return PENDING; // default
    }
}
