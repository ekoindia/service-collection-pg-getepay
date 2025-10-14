package in.getepay.dto;

import lombok.Data;
import java.util.Map;

/**
 * Data Transfer Object (DTO) representing a requery response payload.
 *
 * <p>
 * This class encapsulates the response returned from the payment gateway
 * when querying the status of an existing payment transaction. It provides
 * high-level metadata (merchant ID, terminal ID, status, message) as well as
 * a detailed decrypted inner response containing transaction-specific details.
 * </p>
 *
 * <p><strong>Fields:</strong></p>
 * <ul>
 *   <li>{@code mid} – Merchant ID associated with the transaction.</li>
 *   <li>{@code terminalId} – Terminal ID used for processing the payment.</li>
 *   <li>{@code status} – Current status of the transaction (e.g., SUCCESS, FAILED, PENDING).</li>
 *   <li>{@code message} – Human-readable description of the status or error.</li>
 *   <li>{@code response} – A map containing decrypted transaction details
 *       such as transaction ID, amount, reference number, timestamps,
 *       or gateway-specific fields.</li>
 * </ul>
 *
 * <p><strong>Usage Example:</strong></p>
 * <pre>{@code
 * RequeryResponse response = new RequeryResponse();
 * response.setMid("MERCHANT123");
 * response.setTerminalId("TERM01");
 * response.setStatus("SUCCESS");
 * response.setMessage("Payment completed successfully");
 *
 * Map<String, Object> txnDetails = new HashMap<>();
 * txnDetails.put("paymentId", "TXN987654321");
 * txnDetails.put("amount", "100.00");
 * txnDetails.put("currency", "INR");
 * response.setResponse(txnDetails);
 * }</pre>
 *
 * <p>
 * Applications can use this response object to determine the latest
 * transaction outcome and extract additional details for reconciliation
 * or user-facing messages.
 * </p>
 *
 * @author
 * @since 1.0
 */
@Data
public class RequeryResponse {

    /** Merchant ID associated with the transaction. */
    private String mid;

    /** Terminal ID used for processing the payment. */
    private String terminalId;

    /** Current status of the transaction (e.g., SUCCESS, FAILED, PENDING). */
    private String status;

    /** Human-readable description of the status or error. */
    private String message;

    /**
     * Decrypted transaction details returned from the gateway.
     * Example: transaction ID, amount, reference number, timestamps.
     */
    private Map<String, Object> response;


    /**
     * Gets the merchant ID associated with the transaction.
     *
     * @return the merchant ID
     */
    public String getMid() {
        return mid;
    }

    /**
     * Sets the merchant ID associated with the transaction.
     *
     * @param mid the merchant ID
     */
    public void setMid(String mid) {
        this.mid = mid;
    }

    /**
     * Gets the terminal ID used for processing the payment.
     *
     * @return the terminal ID
     */
    public String getTerminalId() {
        return terminalId;
    }

    /**
     * Sets the terminal ID used for processing the payment.
     *
     * @param terminalId the terminal ID
     */
    public void setTerminalId(String terminalId) {
        this.terminalId = terminalId;
    }

    /**
     * Gets the current status of the transaction.
     *
     * @return the transaction status
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets the current status of the transaction.
     *
     * @param status the transaction status (e.g., SUCCESS, FAILED, PENDING)
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Gets the human-readable message describing the status or error.
     *
     * @return the descriptive message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Sets the human-readable message describing the status or error.
     *
     * @param message the descriptive message
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * Gets the decrypted transaction details returned from the gateway.
     *
     * @return a map of transaction details
     */
    public Map<String, Object> getResponse() {
        return response;
    }

    /**
     * Sets the decrypted transaction details returned from the gateway.
     *
     * @param response a map of transaction details
     */
    public void setResponse(Map<String, Object> response) {
        this.response = response;
    }
}
