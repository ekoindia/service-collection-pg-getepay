package in.getepay.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import org.json.JSONObject;

import javax.xml.bind.annotation.XmlRootElement;

/**
 * Generic API response wrapper used across payment and refund endpoints.
 *
 * <p>
 * This class is a flexible response envelope that can carry metadata along with
 * a typed payload {@code R} (e.g., payment response, refund info, or another DTO).
 * </p>
 *
 * <p><b>Serialization:</b></p>
 * <ul>
 *   <li>Null fields are excluded from JSON output.</li>
 *   <li>Unknown incoming JSON properties are ignored for forward compatibility.</li>
 * </ul>
 *
 * <p><b>Generic parameter:</b> {@code R} — the response payload type.</p>
 *
 * <p><b>Usage:</b></p>
 * <ul>
 *   <li>Controllers and services may return {@code ApiCommonResponse<PaymentResponse>}.</li>
 *   <li>Correlation fields such as {@code ekoTrxnid}, {@code responseCode}, and {@code token}
 *       are used for mapping responses from providers.</li>
 * </ul>
 *
 * @param <R> the payload type of the API response
 */
@XmlRootElement
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ApiCommonResponse<R> {

    /** Human-readable status or response message. */
    private String message;

    /** Numeric status code (e.g., 200 for success, custom codes for errors). */
    private Integer status;

    /** Provider-specific response code. */
    private String responseCode;

    /** EKO transaction identifier, when applicable. */
    private String ekoTrxnid;

    /** Virtual Payment Address (VPA) associated with the transaction. */
    private String vpa;

    /** Flag indicating whether the provided VPA is valid. */
    private String isVPAValid;

    /** Flag indicating whether the provided VPA is valid for AutoPay mandates. */
    private String isAutoPayVPAValid;

    /** Flag indicating whether the provided bank details are valid for AutoPay mandates. */
    private String isAutoPayBankValid;

    /** Account holder name associated with the payer account. */
    private String payerAccountName;

    /** Free-text description or narration for the transaction. */
    private String description;

    /** Transaction amount (typically in INR, formatted as a string). */
    private String amount;

    /** Transaction date (expected format: yyyy-MM-dd). */
    private String trxnDate;

    /** Transaction time (expected format: HH:mm:ss). */
    private String trxnTime;

    /** Display name of the agent or user. */
    private String userName;

    /** Unique code identifying the agent or user. */
    private String userCode;

    /** Mobile number of the customer or agent. */
    private String mobileNumber;

    /** Tracking number used for reconciliation or reference. */
    private String trackingNumber;

    /** Bank-provided transaction identifier. */
    private String bankTid;

    /** Token returned by the provider, often used for session or correlation. */
    private String token;

    /** Reference identifier used for linking related transactions. */
    private String referenceID;

    /** JSON object containing additional VPA-related details. */
    private JSONObject vpaDetails;

    /** Card type (e.g., Debit, Credit). */
    private String cardType;

    /** Payment URL for redirect or hosted checkout flows. */
    private String paymentUrl;


    // ---------------- Getters and Setters ----------------

    /** @return payment URL for hosted checkout or redirect */
    public String getPaymentUrl() {
        return paymentUrl;
    }

    /** @param paymentUrl URL for redirecting the user to complete payment */
    public void setPaymentUrl(String paymentUrl) {
        this.paymentUrl = paymentUrl;
    }

    /** @return response message */
    public String getMessage() {
        return message;
    }

    /** @param message human-readable response message */
    public void setMessage(String message) {
        this.message = message;
    }

    /** @return status code */
    public Integer getStatus() {
        return status;
    }

    /** @param status numeric status code */
    public void setStatus(Integer status) {
        this.status = status;
    }

    /** @return provider response code */
    public String getResponseCode() {
        return responseCode;
    }

    /** @param responseCode provider-specific response code */
    public void setResponseCode(String responseCode) {
        this.responseCode = responseCode;
    }

    /** @return EKO transaction ID */
    public String getEkoTrxnid() {
        return ekoTrxnid;
    }

    /** @param ekoTrxnid EKO transaction identifier */
    public void setEkoTrxnid(String ekoTrxnid) {
        this.ekoTrxnid = ekoTrxnid;
    }

    /** @return Virtual Payment Address */
    public String getVpa() {
        return vpa;
    }

    /** @param vpa VPA used in the transaction */
    public void setVpa(String vpa) {
        this.vpa = vpa;
    }

    /** @return whether the VPA is valid */
    public String getIsVPAValid() {
        return isVPAValid;
    }

    /** @param isVPAValid VPA validity flag */
    public void setIsVPAValid(String isVPAValid) {
        this.isVPAValid = isVPAValid;
    }

    /** @return whether the VPA is valid for AutoPay */
    public String getIsAutoPayVPAValid() {
        return isAutoPayVPAValid;
    }

    /** @param isAutoPayVPAValid AutoPay VPA validity flag */
    public void setIsAutoPayVPAValid(String isAutoPayVPAValid) {
        this.isAutoPayVPAValid = isAutoPayVPAValid;
    }

    /** @return whether bank details are valid for AutoPay */
    public String getIsAutoPayBankValid() {
        return isAutoPayBankValid;
    }

    /** @param isAutoPayBankValid AutoPay bank validity flag */
    public void setIsAutoPayBankValid(String isAutoPayBankValid) {
        this.isAutoPayBankValid = isAutoPayBankValid;
    }

    /** @return payer account holder name */
    public String getPayerAccountName() {
        return payerAccountName;
    }

    /** @param payerAccountName payer account name */
    public void setPayerAccountName(String payerAccountName) {
        this.payerAccountName = payerAccountName;
    }

    /** @return transaction description */
    public String getDescription() {
        return description;
    }

    /** @param description free-text transaction description */
    public void setDescription(String description) {
        this.description = description;
    }

    /** @return transaction amount */
    public String getAmount() {
        return amount;
    }

    /** @param amount transaction amount */
    public void setAmount(String amount) {
        this.amount = amount;
    }

    /** @return transaction date */
    public String getTrxnDate() {
        return trxnDate;
    }

    /** @param trxnDate transaction date */
    public void setTrxnDate(String trxnDate) {
        this.trxnDate = trxnDate;
    }

    /** @return transaction time */
    public String getTrxnTime() {
        return trxnTime;
    }

    /** @param trxnTime transaction time */
    public void setTrxnTime(String trxnTime) {
        this.trxnTime = trxnTime;
    }

    /** @return agent/user name */
    public String getUserName() {
        return userName;
    }

    /** @param userName agent or user display name */
    public void setUserName(String userName) {
        this.userName = userName;
    }

    /** @return user code */
    public String getUserCode() {
        return userCode;
    }

    /** @param userCode agent or user identifier */
    public void setUserCode(String userCode) {
        this.userCode = userCode;
    }

    /** @return mobile number */
    public String getMobileNumber() {
        return mobileNumber;
    }

    /** @param mobileNumber customer/agent mobile number */
    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    /** @return tracking number */
    public String getTrackingNumber() {
        return trackingNumber;
    }

    /** @param trackingNumber reconciliation tracking number */
    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }

    /** @return bank transaction ID */
    public String getBankTid() {
        return bankTid;
    }

    /** @param bankTid bank-provided transaction ID */
    public void setBankTid(String bankTid) {
        this.bankTid = bankTid;
    }

    /** @return provider token */
    public String getToken() {
        return token;
    }

    /** @param token provider-issued token */
    public void setToken(String token) {
        this.token = token;
    }

    /** @return reference ID */
    public String getReferenceID() {
        return referenceID;
    }

    /** @param referenceID external reference ID */
    public void setReferenceID(String referenceID) {
        this.referenceID = referenceID;
    }

    /** @return VPA details JSON */
    public JSONObject getVpaDetails() {
        return vpaDetails;
    }

    /** @param vpaDetails structured VPA details JSON */
    public void setVpaDetails(JSONObject vpaDetails) {
        this.vpaDetails = vpaDetails;
    }

    /** @return card type */
    public String getCardType() {
        return cardType;
    }

    /** @param cardType card type (Debit/Credit) */
    public void setCardType(String cardType) {
        this.cardType = cardType;
    }
}
