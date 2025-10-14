package in.getepay.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Data Transfer Object (DTO) representing a refund request payload.
 *
 * <p>
 * This class encapsulates the input parameters required to initiate
 * a refund for a previously completed payment transaction. It is typically
 * serialized into JSON before being sent to the payment gateway or
 * refund service API.
 * </p>
 *
 * <p><strong>Serialization Notes:</strong></p>
 * <ul>
 *   <li>{@link JsonInclude}(JsonInclude.Include.NON_NULL) ensures only
 *       non-null fields are included in the JSON request, preventing empty
 *       or unused fields from being transmitted.</li>
 * </ul>
 *
 * <p><strong>Fields:</strong></p>
 * <ul>
 *   <li>{@code mid} – Merchant ID assigned by the payment provider.</li>
 *   <li>{@code terminalId} – Terminal/device ID where the original transaction occurred.</li>
 *   <li>{@code transactionId} – Payment gateway transaction ID for the
 *       original payment that is being refunded.</li>
 *   <li>{@code refundRefNo} – Unique merchant-generated reference number
 *       for this refund request, used for tracking and reconciliation.</li>
 *   <li>{@code amount} – Refund amount (formatted as a string, typically
 *       with two decimal places, e.g., {@code "100.00"}).</li>
 *   <li>{@code description} – Optional human-readable note describing the refund reason.</li>
 * </ul>
 *
 * <p><strong>Usage Example:</strong></p>
 * <pre>{@code
 * RefundRequest refund = new RefundRequest();
 * refund.setMid("MERCHANT123");
 * refund.setTerminalId("TERM01");
 * refund.setTransactionId("PGTXN123456");
 * refund.setRefundRefNo("REFUND001");
 * refund.setAmount("250.00");
 * refund.setDescription("Customer requested refund for duplicate charge");
 * }</pre>
 *
 * @author
 * @since 1.0
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RefundRequest {

    /** Merchant ID assigned by the payment provider. */
    private String mid;

    /** Terminal/device ID where the original transaction occurred. */
    private String terminalId;

    /** Payment gateway transaction ID for the original payment being refunded. */
    private String transactionId;

    /** Unique merchant-generated reference number for this refund request. */
    private String refundRefNo;

    /** Refund amount (string format, e.g., "100.00"). */
    private String amount;

    /** Optional note or remark describing the refund reason. */
    private String description;

    // -------------------- Getters and Setters --------------------

    /**
     * Gets the merchant ID.
     *
     * @return merchant ID.
     */
    public String getMid() {
        return mid;
    }

    /**
     * Sets the merchant ID.
     *
     * @param mid merchant ID string.
     */
    public void setMid(String mid) {
        this.mid = mid;
    }

    /**
     * Gets the terminal ID where the original transaction occurred.
     *
     * @return terminal ID string.
     */
    public String getTerminalId() {
        return terminalId;
    }

    /**
     * Sets the terminal ID where the original transaction occurred.
     *
     * @param terminalId terminal/device ID.
     */
    public void setTerminalId(String terminalId) {
        this.terminalId = terminalId;
    }

    /**
     * Gets the payment gateway transaction ID for the original payment.
     *
     * @return transaction ID string.
     */
    public String getTransactionId() {
        return transactionId;
    }

    /**
     * Sets the payment gateway transaction ID for the original payment.
     *
     * @param transactionId transaction ID string.
     */
    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    /**
     * Gets the unique merchant-generated reference number for this refund.
     *
     * @return refund reference number string.
     */
    public String getRefundRefNo() {
        return refundRefNo;
    }

    /**
     * Sets the unique merchant-generated reference number for this refund.
     *
     * @param refundRefNo refund reference number string.
     */
    public void setRefundRefNo(String refundRefNo) {
        this.refundRefNo = refundRefNo;
    }

    /**
     * Gets the refund amount.
     *
     * @return refund amount string.
     */
    public String getAmount() {
        return amount;
    }

    /**
     * Sets the refund amount.
     *
     * @param amount refund amount string, formatted as "100.00".
     */
    public void setAmount(String amount) {
        this.amount = amount;
    }

    /**
     * Gets the refund description.
     *
     * @return description string.
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the refund description.
     *
     * @param description human-readable description string.
     */
    public void setDescription(String description) {
        this.description = description;
    }
}
