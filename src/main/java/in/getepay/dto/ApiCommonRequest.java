package in.getepay.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.json.JSONObject;

import javax.xml.bind.annotation.XmlRootElement;

/**
 * Represents a common API request wrapper used across payment and refund endpoints.
 *
 * <p>
 * This POJO is intentionally permissive for JSON deserialization:
 * <ul>
 *   <li>Unknown JSON properties will be ignored.</li>
 *   <li>Null fields are not included in serialized JSON output.</li>
 * </ul>
 * </p>
 *
 * <p>
 * Typical usage: controllers/services accept an instance of this class for
 * generic request handling, or convert to/from more specific request DTOs.
 * </p>
 *
 * <p><b>Notes:</b></p>
 * <ul>
 *   <li>{@code initiatorId} maps to user_code or wallet id depending on the flow.</li>
 *   <li>{@code vpaDetails} may contain structured VPA-related JSON for validation/penny-drop flows.</li>
 * </ul>
 */
@XmlRootElement
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiCommonRequest {

    /** Generic response or status message. */
    private String message;

    /** Numeric status code representing request state. */
    private Integer status;

    /** API response code returned from upstream system. */
    private String responseCode;

    /** EKO transaction identifier (if applicable). */
    private String ekoTrxnid;

    /** Virtual Payment Address (UPI). */
    private String vpa;

    /** Flag indicating whether the given VPA is valid. */
    private String isVPAValid;

    /** Flag indicating whether the given VPA is valid for AutoPay mandates. */
    private String isAutoPayVPAValid;

    /** Flag indicating whether the bank details are valid for AutoPay mandates. */
    private String isAutoPayBankValid;

    /** Name of the account holder making the payment. */
    private String payerAccountName;

    /** Free-text description or narration for the transaction. */
    private String description;

    /** Transaction amount (typically in INR, as a string for compatibility). */
    private String amount;

    /** Transaction date (format: yyyy-MM-dd). */
    private String trxnDate;

    /** Transaction time (format: HH:mm:ss). */
    private String trxnTime;

    /** Agent/user display name. */
    @JsonProperty("agentName")
    private String userName;

    /** Agent/user code identifier. */
    private String userCode;

    /** Initiator ID, maps to user_code or wallet id depending on the flow. */
    @JsonProperty("initiator_id")
    private String initiatorId;

    /** Tracking number used for reconciliation. */
    private String trackingNumber;

    /** Bank-generated transaction ID. */
    private String bankTid;

    /** Internal process identifier. */
    private String processID;

    /** External reference identifier. */
    private String referenceID;

    /** JSON object containing VPA-related details for validation flows. */
    private JSONObject vpaDetails;

    /** Callback/return URL for client redirection after processing. */
    private String returnUrl;

    /** Card type (e.g., Debit, Credit). */
    private String cardType;

    /** Beneficiary's full name. */
    private String beneficiaryName;

    /** Customer or agent email address. */
    private String email;


    // ---------------- Getters and Setters ----------------

    /**
     * Gets the beneficiary name.
     * @return beneficiaryName
     */
    public String getBeneficiaryName() {
        return beneficiaryName;
    }

    /**
     * Sets the beneficiary name.
     * @param beneficiaryName beneficiary's full name
     */
    public void setBeneficiaryName(String beneficiaryName) {
        this.beneficiaryName = beneficiaryName;
    }

    /**
     * Gets the return URL.
     * @return returnUrl
     */
    public String getReturnUrl() {
        return returnUrl;
    }

    /**
     * Sets the return URL.
     * @param returnUrl callback/redirect URL
     */
    public void setReturnUrl(String returnUrl) {
        this.returnUrl = returnUrl;
    }

    /** @return message */
    public String getMessage() {
        return message;
    }

    /** @param message generic response message */
    public void setMessage(String message) {
        this.message = message;
    }

    /** @return status */
    public Integer getStatus() {
        return status;
    }

    /** @param status numeric status */
    public void setStatus(Integer status) {
        this.status = status;
    }

    /** @return responseCode */
    public String getResponseCode() {
        return responseCode;
    }

    /** @param responseCode API response code */
    public void setResponseCode(String responseCode) {
        this.responseCode = responseCode;
    }

    /** @return ekoTrxnid */
    public String getEkoTrxnid() {
        return ekoTrxnid;
    }

    /** @param ekoTrxnid EKO transaction ID */
    public void setEkoTrxnid(String ekoTrxnid) {
        this.ekoTrxnid = ekoTrxnid;
    }

    /** @return vpa */
    public String getVpa() {
        return vpa;
    }

    /** @param vpa Virtual Payment Address */
    public void setVpa(String vpa) {
        this.vpa = vpa;
    }

    /** @return isVPAValid */
    public String getIsVPAValid() {
        return isVPAValid;
    }

    /** @param isVPAValid validity flag */
    public void setIsVPAValid(String isVPAValid) {
        this.isVPAValid = isVPAValid;
    }

    /** @return isAutoPayVPAValid */
    public String getIsAutoPayVPAValid() {
        return isAutoPayVPAValid;
    }

    /** @param isAutoPayVPAValid autopay VPA validity */
    public void setIsAutoPayVPAValid(String isAutoPayVPAValid) {
        this.isAutoPayVPAValid = isAutoPayVPAValid;
    }

    /** @return isAutoPayBankValid */
    public String getIsAutoPayBankValid() {
        return isAutoPayBankValid;
    }

    /** @param isAutoPayBankValid autopay bank validity */
    public void setIsAutoPayBankValid(String isAutoPayBankValid) {
        this.isAutoPayBankValid = isAutoPayBankValid;
    }

    /** @return payerAccountName */
    public String getPayerAccountName() {
        return payerAccountName;
    }

    /** @param payerAccountName payer account name */
    public void setPayerAccountName(String payerAccountName) {
        this.payerAccountName = payerAccountName;
    }

    /** @return description */
    public String getDescription() {
        return description;
    }

    /** @param description transaction description */
    public void setDescription(String description) {
        this.description = description;
    }

    /** @return amount */
    public String getAmount() {
        return amount;
    }

    /** @param amount transaction amount */
    public void setAmount(String amount) {
        this.amount = amount;
    }

    /** @return trxnDate */
    public String getTrxnDate() {
        return trxnDate;
    }

    /** @param trxnDate transaction date */
    public void setTrxnDate(String trxnDate) {
        this.trxnDate = trxnDate;
    }

    /** @return trxnTime */
    public String getTrxnTime() {
        return trxnTime;
    }

    /** @param trxnTime transaction time */
    public void setTrxnTime(String trxnTime) {
        this.trxnTime = trxnTime;
    }

    /** @return userName */
    public String getUserName() {
        return userName;
    }

    /** @param userName agent name */
    public void setUserName(String userName) {
        this.userName = userName;
    }

    /** @return userCode */
    public String getUserCode() {
        return userCode;
    }

    /** @param userCode agent code */
    public void setUserCode(String userCode) {
        this.userCode = userCode;
    }

    /** @return trackingNumber */
    public String getTrackingNumber() {
        return trackingNumber;
    }

    /** @param trackingNumber tracking number */
    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }

    /** @return bankTid */
    public String getBankTid() {
        return bankTid;
    }

    /** @param bankTid bank transaction ID */
    public void setBankTid(String bankTid) {
        this.bankTid = bankTid;
    }

    /** @return processID */
    public String getProcessID() {
        return processID;
    }

    /** @param processID internal process ID */
    public void setProcessID(String processID) {
        this.processID = processID;
    }

    /** @return referenceID */
    public String getReferenceID() {
        return referenceID;
    }

    /** @param referenceID external reference ID */
    public void setReferenceID(String referenceID) {
        this.referenceID = referenceID;
    }

    /** @return vpaDetails */
    public JSONObject getVpaDetails() {
        return vpaDetails;
    }

    /** @param vpaDetails structured VPA details */
    public void setVpaDetails(JSONObject vpaDetails) {
        this.vpaDetails = vpaDetails;
    }

    /** @return cardType */
    public String getCardType() {
        return cardType;
    }

    /** @param cardType card type */
    public void setCardType(String cardType) {
        this.cardType = cardType;
    }

    /** @return initiatorId */
    public String getInitiatorId() {
        return initiatorId;
    }

    /** @param initiatorId initiator identifier */
    public void setInitiatorId(String initiatorId) {
        this.initiatorId = initiatorId;
    }

    /** @return email */
    public String getEmail() {
        return email;
    }

    /** @param email customer or agent email */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * String representation for debugging/logging.
     * @return string with key fields
     */
    @Override
    public String toString() {
        return "ApiCommonRequest{" +
                "amount='" + amount + '\'' +
                ", ekoTrxnid='" + ekoTrxnid + '\'' +
                ", vpa='" + vpa + '\'' +
                ", description='" + description + '\'' +
                ", userName='" + userName + '\'' +
                ", userCode='" + userCode + '\'' +
                ", initiatorId='" + initiatorId + '\'' +
                '}';
    }
}
