package in.getepay.dto;

import lombok.Data;

/**
 * Data Transfer Object (DTO) representing a requery request payload.
 *
 * <p>
 * This class is used to query the status of an existing payment transaction
 * from the payment gateway. The request typically contains the merchant
 * identifiers and transaction reference details that allow the gateway
 * to locate and return the transaction status.
 * </p>
 *
 * <p><strong>Fields:</strong></p>
 * <ul>
 *   <li>{@code mid} – Merchant ID allocated by the payment gateway.</li>
 *   <li>{@code terminalId} – Terminal ID linked to the merchant’s account.</li>
 *   <li>{@code paymentId} – Unique payment ID (maps to {@code payments.getepay_txn_id}) generated during the original transaction.</li>
 *   <li>{@code referenceNo} – Optional field; merchant’s own reference number (can be left empty).</li>
 *   <li>{@code status} – Optional field; status filter or prefilled status for reconciliation (can be left empty).</li>
 * </ul>
 *
 * <p><strong>Usage Example:</strong></p>
 * <pre>{@code
 * RequeryRequest request = new RequeryRequest();
 * request.setMid("MERCHANT123");
 * request.setTerminalId("TERM01");
 * request.setPaymentId("TXN987654321");
 * request.setReferenceNo("");
 * request.setStatus("");
 * }</pre>
 *
 * <p>
 * The payment gateway will use this request to fetch and return
 * the latest status of the referenced transaction.
 * </p>
 *
 * @author
 * @since 1.0
 */
@Data
public class RequeryRequest {

    /** Merchant ID allocated by the payment gateway. */
    private String mid;

    /** Terminal ID linked to the merchant’s account. */
    private String terminalId;

    /**
     * Unique payment ID generated during the original transaction.
     * Maps to {@code payments.getepay_txn_id}.
     */
    private String paymentId;

    /**
     * Optional field – merchant’s own reference number.
     * Can be left empty.
     */
    private String referenceNo;

    /**
     * Optional field – status filter or prefilled status for reconciliation.
     * Can be left empty.
     */
    private String status;

    /**
     * Gets the merchant ID allocated by the payment gateway.
     *
     * @return the merchant ID
     */
    public String getMid() {
        return mid;
    }

    /**
     * Sets the merchant ID allocated by the payment gateway.
     *
     * @param mid the merchant ID
     */
    public void setMid(String mid) {
        this.mid = mid;
    }

    /**
     * Gets the terminal ID linked to the merchant’s account.
     *
     * @return the terminal ID
     */
    public String getTerminalId() {
        return terminalId;
    }

    /**
     * Sets the terminal ID linked to the merchant’s account.
     *
     * @param terminalId the terminal ID
     */
    public void setTerminalId(String terminalId) {
        this.terminalId = terminalId;
    }

    /**
     * Gets the unique payment ID generated during the original transaction.
     *
     * @return the payment ID
     */
    public String getPaymentId() {
        return paymentId;
    }

    /**
     * Sets the unique payment ID generated during the original transaction.
     *
     * @param paymentId the payment ID
     */
    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    /**
     * Gets the merchant’s own reference number (optional).
     *
     * @return the reference number, or empty if not set
     */
    public String getReferenceNo() {
        return referenceNo;
    }

    /**
     * Sets the merchant’s own reference number (optional).
     *
     * @param referenceNo the reference number (can be empty)
     */
    public void setReferenceNo(String referenceNo) {
        this.referenceNo = referenceNo;
    }

    /**
     * Gets the status filter or prefilled status for reconciliation (optional).
     *
     * @return the status value, or empty if not set
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets the status filter or prefilled status for reconciliation (optional).
     *
     * @param status the status value (can be empty)
     */
    public void setStatus(String status) {
        this.status = status;
    }
}
