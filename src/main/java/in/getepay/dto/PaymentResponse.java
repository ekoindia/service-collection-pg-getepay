package in.getepay.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

/**
 * Data Transfer Object (DTO) representing a payment response payload.
 *
 * <p>
 * This class encapsulates the structured response returned by the
 * payment gateway after processing a transaction request. It provides
 * details such as transaction status, merchant identifiers, gateway messages,
 * and redirect URLs.
 * </p>
 *
 * <p><strong>Serialization Notes:</strong></p>
 * <ul>
 *   <li>{@link JsonInclude}(JsonInclude.Include.ALWAYS) ensures all fields are
 *       included in the serialized JSON, even if null.</li>
 *   <li>{@link JsonIgnoreProperties}(ignoreUnknown = true) allows deserialization
 *       to ignore unmapped/extra JSON fields gracefully.</li>
 *   <li>{@link Data} (Lombok) generates boilerplate code (getters, setters,
 *       equals, hashCode, toString).</li>
 * </ul>
 *
 * <p><strong>Core Fields:</strong></p>
 * <ul>
 *   <li>{@code status} – Status of the transaction (e.g., "SUCCESS", "FAILURE", "PENDING").</li>
 *   <li>{@code message} – Descriptive message returned by the payment gateway
 *       (e.g., error description or success confirmation).</li>
 *   <li>{@code mid} – Merchant ID associated with the transaction.</li>
 *   <li>{@code terminalId} – Terminal/device identifier used for the transaction.</li>
 *   <li>{@code response} – Raw or structured JSON/XML payload returned by the gateway.</li>
 *   <li>{@code ru} – Redirect/return URL to which the customer should be sent after payment.</li>
 * </ul>
 *
 * <p><strong>Usage Example:</strong></p>
 * <pre>{@code
 * PaymentResponse response = new PaymentResponse();
 * response.setStatus("SUCCESS");
 * response.setMessage("Transaction processed successfully");
 * response.setMid("MERCHANT123");
 * response.setTerminalId("TERM001");
 * response.setResponse("{\"txnId\":\"TXN12345\"}");
 * response.setRu("https://merchant.com/callback");
 * }</pre>
 *
 * @author
 * @since 1.0
 */
@JsonInclude(JsonInclude.Include.ALWAYS)
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class PaymentResponse {

    /** Status of the transaction (e.g., "SUCCESS", "FAILURE", "PENDING"). */
    private String status;

    /** Human-readable message from the payment gateway (success confirmation or error detail). */
    private String message;

    /** Merchant ID assigned by the payment service provider. */
    private String mid;

    /** Identifier of the merchant’s terminal or device used in the transaction. */
    private String terminalId;

    /** Raw or structured response body from the payment gateway. */
    private String response;

    /** Redirect or return URL for the customer after payment completion. */
    private String ru;

    // -------------------- Getters and Setters --------------------

    /**
     * Gets the transaction status.
     *
     * @return status value (e.g., "SUCCESS", "FAILURE").
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets the transaction status.
     *
     * @param status transaction status value.
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Gets the descriptive gateway message.
     *
     * @return message string.
     */
    public String getMessage() {
        return message;
    }

    /**
     * Sets the descriptive gateway message.
     *
     * @param message message string.
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * Gets the merchant ID associated with the transaction.
     *
     * @return merchant ID.
     */
    public String getMid() {
        return mid;
    }

    /**
     * Sets the merchant ID for the transaction.
     *
     * @param mid merchant ID string.
     */
    public void setMid(String mid) {
        this.mid = mid;
    }

    /**
     * Gets the terminal/device identifier used for the transaction.
     *
     * @return terminal ID.
     */
    public String getTerminalId() {
        return terminalId;
    }

    /**
     * Sets the terminal/device identifier for the transaction.
     *
     * @param terminalId terminal ID string.
     */
    public void setTerminalId(String terminalId) {
        this.terminalId = terminalId;
    }

    /**
     * Gets the raw or structured response payload.
     *
     * @return response payload string.
     */
    public String getResponse() {
        return response;
    }

    /**
     * Sets the raw or structured response payload.
     *
     * @param response response payload string.
     */
    public void setResponse(String response) {
        this.response = response;
    }

    /**
     * Gets the return/redirect URL for the customer.
     *
     * @return return URL string.
     */
    public String getRu() {
        return ru;
    }

    /**
     * Sets the return/redirect URL for the customer.
     *
     * @param ru return URL string.
     */
    public void setRu(String ru) {
        this.ru = ru;
    }

    // -------------------- Utility --------------------

    /**
     * Returns a string representation of the payment response.
     *
     * @return formatted string with field values.
     */
    @Override
    public String toString() {
        return "PaymentResponse{" +
                "status='" + status + '\'' +
                ", message='" + message + '\'' +
                ", mid='" + mid + '\'' +
                ", terminalId='" + terminalId + '\'' +
                ", response='" + response + '\'' +
                ", ru='" + ru + '\'' +
                '}';
    }
}
