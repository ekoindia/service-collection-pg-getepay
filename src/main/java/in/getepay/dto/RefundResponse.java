package in.getepay.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Map;

/**
 * Data Transfer Object (DTO) representing a refund response payload.
 *
 * <p>
 * This class encapsulates the response returned from the payment gateway
 * or refund API after a refund request is processed. It provides information
 * about the overall status of the refund request along with any detailed
 * response data returned by the gateway.
 * </p>
 *
 * <p><strong>Serialization Notes:</strong></p>
 * <ul>
 *   <li>{@code @JsonInclude(JsonInclude.Include.NON_NULL)} ensures that
 *       only non-null fields are included in the serialized JSON.</li>
 * </ul>
 *
 * <p><strong>Fields:</strong></p>
 * <ul>
 *   <li>{@code status} – Refund processing status (e.g., "SUCCESS", "FAILED", "PENDING").</li>
 *   <li>{@code message} – Human-readable description or error message associated with the refund.</li>
 *   <li>{@code mid} – Merchant ID associated with the refund transaction.</li>
 *   <li>{@code terminalId} – Terminal ID or device identifier used during the refund.</li>
 *   <li>{@code response} – Decrypted inner response from the payment gateway.
 *       Typically contains transaction-level details such as refund reference,
 *       gateway transaction ID, timestamps, or reconciliation data.</li>
 * </ul>
 *
 * <p><strong>Usage Example:</strong></p>
 * <pre>{@code
 * RefundResponse refundResponse = new RefundResponse();
 * refundResponse.setStatus("SUCCESS");
 * refundResponse.setMessage("Refund processed successfully");
 * refundResponse.setMid("MERCHANT123");
 * refundResponse.setTerminalId("TERM01");
 *
 * Map<String, Object> details = new HashMap<>();
 * details.put("refundRefNo", "REF12345");
 * details.put("refundAmount", "250.00");
 * refundResponse.setResponse(details);
 * }</pre>
 *
 * @author
 * @since 1.0
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RefundResponse {

    /** Refund processing status (e.g., "SUCCESS", "FAILED", "PENDING"). */
    private String status;

    /** Human-readable description or error message associated with the refund. */
    private String message;

    /** Merchant ID associated with the refund transaction. */
    private String mid;

    /** Terminal ID or device identifier used during the refund. */
    private String terminalId;

    /**
     * Decrypted inner response from the payment gateway.
     * Typically contains transaction-level details such as refund reference,
     * gateway transaction ID, timestamps, or reconciliation data.
     */
    private Map<String,Object> response;

    /**
     * Gets the refund processing status.
     *
     * @return the refund status (e.g., "SUCCESS", "FAILED", "PENDING")
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets the refund processing status.
     *
     * @param status the refund status (e.g., "SUCCESS", "FAILED", "PENDING")
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Gets the human-readable description or error message.
     *
     * @return the message associated with the refund
     */
    public String getMessage() {
        return message;
    }

    /**
     * Sets the human-readable description or error message.
     *
     * @param message the message to associate with the refund
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * Gets the merchant ID linked to this refund transaction.
     *
     * @return the merchant ID
     */
    public String getMid() {
        return mid;
    }

    /**
     * Sets the merchant ID linked to this refund transaction.
     *
     * @param mid the merchant ID
     */
    public void setMid(String mid) {
        this.mid = mid;
    }

    /**
     * Gets the terminal ID used during the refund transaction.
     *
     * @return the terminal ID
     */
    public String getTerminalId() {
        return terminalId;
    }

    /**
     * Sets the terminal ID used during the refund transaction.
     *
     * @param terminalId the terminal ID
     */
    public void setTerminalId(String terminalId) {
        this.terminalId = terminalId;
    }

    /**
     * Gets the decrypted inner response from the payment gateway.
     *
     * @return a map containing transaction-level details such as refund reference,
     *         gateway transaction ID, timestamps, or reconciliation data
     */
    public Map<String, Object> getResponse() {
        return response;
    }

    /**
     * Sets the decrypted inner response from the payment gateway.
     *
     * @param response a map containing transaction-level details such as refund reference,
     *                 gateway transaction ID, timestamps, or reconciliation data
     */
    public void setResponse(Map<String, Object> response) {
        this.response = response;
    }
}
