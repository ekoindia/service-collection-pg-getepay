package in.getepay.service;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import in.getepay.dto.ApiCommonRequest;
import in.getepay.dto.ApiCommonResponse;
import in.getepay.dto.PaymentRequest;
import in.getepay.dto.PaymentResponse;
import in.getepay.model.ApiLog;
import in.getepay.model.Payment;
import in.getepay.repository.ApiLogRepository;
import in.getepay.repository.PaymentRepository;
import in.getepay.util.AesUtil;
import in.getepay.util.ConfigurationConstant;
import in.getepay.util.HttpUtils;
import in.getepay.util.PaymentStatus;
import lombok.extern.slf4j.Slf4j;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * Service handling payment initiation (/pay) lifecycle.
 *
 * <p><b>Responsibilities:</b></p>
 * <ul>
 *   <li>Builds payment request payload from {@link ApiCommonRequest}</li>
 *   <li>Persists {@link Payment} INIT state into DB</li>
 *   <li>Encrypts and sends payload to Getepay API</li>
 *   <li>Decrypts gateway response and updates payment record</li>
 *   <li>Logs request/response into {@link ApiLog} for audit</li>
 * </ul>
 *
 * <p>Configuration values are injected from <code>application.yml</code>
 * under the <code>getepay.*</code> namespace.</p>
 */
@Slf4j
@Service
public class PayService {

    private final PaymentRepository paymentRepo;
    private final ApiLogRepository apiLogRepo;
    private final ObjectMapper mapper;

    // === Injected configs from environment variables ===
    @Value("${GETEPAY_MID}")
    private String mid;

    @Value("${GETEPAY_TERMINAL_ID}")
    private String terminalId;

    @Value("${GETEPAY_AES_KEY}")
    private String aesKey;

    @Value("${GETEPAY_AES_IV}")
    private String aesIv;

    @Value("${GETEPAY_GENERATE_INVOICE_URL}")
    private String payUrl;

    @Value("${GETEPAY_RETURN_URL}")
    private String returnUrl;

    @Value("${GETEPAY_CALLBACK_URL}")
    private String callbackUrl;

    public PayService(PaymentRepository paymentRepo, ApiLogRepository apiLogRepo) {
        this.paymentRepo = paymentRepo;
        this.apiLogRepo = apiLogRepo;
        this.mapper = new ObjectMapper();
        this.mapper.setSerializationInclusion(JsonInclude.Include.ALWAYS);
    }

    /**
     * Initiates a payment transaction.
     *
     * @param apiRequest request object containing merchant/user/payment details
     * @return {@link ApiCommonResponse} response back to client
     */
    public ApiCommonResponse initiatePayment(ApiCommonRequest apiRequest) {
        ApiCommonResponse apiResponse = new ApiCommonResponse();
        String txnId = apiRequest.getEkoTrxnid() != null ?
                apiRequest.getEkoTrxnid() : "TXN-" + System.currentTimeMillis();

        try {
            // Build request
            PaymentRequest paymentRequest = createPaymentRequest(apiRequest);

            // Save INIT payment in DB
            Payment p = createPaymentEntity(txnId, apiRequest);
            paymentRepo.save(p);

            // Encrypt payload
            String json = mapper.writeValueAsString(paymentRequest);
            log.info("[{}] Final JSON before encryption: {}", ConfigurationConstant.PAY_BASE, json);

            if (aesKey == null || aesIv == null || payUrl == null) {
                apiResponse.setStatus(PaymentStatus.FAILED.getCode());
                apiResponse.setMessage(ConfigurationConstant.MSG_CONFIG_ERROR);
                return apiResponse;
            }

            String encData = AesUtil.encryptHex(json, aesKey, aesIv);
            Map<String, Object> postPayload = new HashMap<>();
            postPayload.put("mid", paymentRequest.getMid());
            postPayload.put("terminalId", paymentRequest.getTerminalId());
            postPayload.put("req", encData);

            String postJson = mapper.writeValueAsString(postPayload);

            // Save API request log
            ApiLog al = new ApiLog(postJson);
            al.setPaymentId(p.getPaymentId());
            al.setCreatedAt(new Date());
            apiLogRepo.save(al);

            log.info("[{}] Sending encrypted request to: {}", ConfigurationConstant.PAY_BASE, payUrl);
            String rawResponse = HttpUtils.post(payUrl, postPayload);
            log.info("[{}] Raw response: {}", ConfigurationConstant.PAY_BASE, rawResponse);

            if (rawResponse == null || rawResponse.isEmpty()) {
                throw new Exception(ConfigurationConstant.MSG_EMPTY_GATEWAY_RESP);
            }

            // Parse outer response
            PaymentResponse gatewayResponse = mapper.readValue(rawResponse, PaymentResponse.class);

            // Decrypt response if present
            String decrypted = null;
            if (gatewayResponse.getResponse() != null && !gatewayResponse.getResponse().isEmpty()) {
                decrypted = AesUtil.decryptHex(gatewayResponse.getResponse(), aesKey, aesIv);
                log.info("[{}] Decrypted response: {}", ConfigurationConstant.PAY_BASE, decrypted);
            }

            // Update Payment entity
            updatePaymentEntity(p, decrypted);

            // Update ApiLog
            al.setResponse(rawResponse);
            al.setResponseStatus(200); // successful call
            al.setUpdatedAt(new Date());
            apiLogRepo.save(al);

            // Map into ApiCommonResponse
            apiResponse.setDescription(gatewayResponse.getMessage());
            apiResponse.setStatus(PaymentStatus.PENDING.getCode());
            apiResponse.setResponseCode(ConfigurationConstant.RESPONSE_CODE_PENDING);
            apiResponse.setEkoTrxnid(paymentRequest.getMerchantTransactionId());
            apiResponse.setAmount(paymentRequest.getAmount());
            apiResponse.setTrxnDate(paymentRequest.getTransactionDate());
            apiResponse.setUserName(apiRequest.getUserName());
            apiResponse.setUserCode(apiRequest.getUserCode());
            apiResponse.setMobileNumber(apiRequest.getInitiatorId());
            apiResponse.setMessage(paymentRequest.getTxnNote());
            apiResponse.setVpa(paymentRequest.getVpa());

            // Extract identifiers from decrypted payload
            if (decrypted != null) {
                JsonNode node = mapper.readTree(decrypted);
                if (node.has("paymentId")) apiResponse.setReferenceID(node.get("paymentId").asText());
                if (node.has("token")) apiResponse.setToken(node.get("token").asText());
                if (node.has("paymentUrl")) apiResponse.setPaymentUrl(node.get("paymentUrl").asText());
            }
            apiResponse.setEkoTrxnid(apiRequest.getEkoTrxnid());
            log.info("Final ApiCommonResponse: {}", mapper.writeValueAsString(apiResponse));
            return apiResponse;

        } catch (Exception ex) {
            log.error("Exception while processing payment for txnId={}", txnId, ex);
            apiResponse.setStatus(PaymentStatus.FAILED.getCode());
            apiResponse.setMessage(ConfigurationConstant.MSG_PAYMENT_ERROR + ex.getMessage());
            return apiResponse;
        }
    }

    /**
     * Builds the request object for the payment gateway.
     */
    private PaymentRequest createPaymentRequest(ApiCommonRequest apiRequest) {
        PaymentRequest paymentRequest = new PaymentRequest();
        paymentRequest.setMid(mid);
        paymentRequest.setTerminalId(terminalId);
        paymentRequest.setAmount(apiRequest.getAmount() != null ? apiRequest.getAmount() : ConfigurationConstant.DEFAULT_AMOUNT);
        paymentRequest.setMerchantTransactionId(apiRequest.getEkoTrxnid() != null ? apiRequest.getEkoTrxnid() : "");
        paymentRequest.setTransactionDate(apiRequest.getTrxnDate());
        paymentRequest.setUdf1(apiRequest.getInitiatorId() != null ? apiRequest.getInitiatorId() : "");
        paymentRequest.setUdf2(apiRequest.getEmail() != null ? apiRequest.getEmail() : "");
        paymentRequest.setUdf3(apiRequest.getUserName() != null ? apiRequest.getUserName() : "");
        paymentRequest.setUdf4(apiRequest.getUserCode() != null ? apiRequest.getUserCode() : "");
        paymentRequest.setRu(apiRequest.getReturnUrl() != null ? apiRequest.getReturnUrl() : returnUrl);
        paymentRequest.setCallbackUrl(callbackUrl);
        paymentRequest.setCurrency(ConfigurationConstant.DEFAULT_CURRENCY);
        paymentRequest.setPaymentMode(ConfigurationConstant.DEFAULT_PAYMENT_MODE);
        paymentRequest.setTxnType(ConfigurationConstant.DEFAULT_TXN_TYPE);
        paymentRequest.setProductType(ConfigurationConstant.DEFAULT_PRODUCT_TYPE);
        paymentRequest.setTxnNote(apiRequest.getDescription() != null ? apiRequest.getDescription() : "");
        paymentRequest.setVpa(apiRequest.getVpa() != null ? apiRequest.getVpa() : "");
        return paymentRequest;
    }

    /**
     * Creates a new Payment entity in INITIATED state.
     */
    private Payment createPaymentEntity(String txnId, ApiCommonRequest apiRequest) {
        Payment p = new Payment();
        p.setPaymentId(apiRequest.getEkoTrxnid());
        p.setMid(mid);
        p.setAmount(Double.valueOf(apiRequest.getAmount()));
        p.setStatus(String.valueOf(PaymentStatus.PENDING.getCode()));
        p.setResponseCode(ConfigurationConstant.RESPONSE_CODE_INIT);
        p.setCreatedAt(new Date());
        p.setUpdatedAt(new Date());

        p.setInitiatorId(apiRequest.getInitiatorId());
        p.setPayerName(apiRequest.getUserName());
        p.setVpa(apiRequest.getVpa());
        p.setBeneficiaryName(apiRequest.getBeneficiaryName());
        p.setRemark(apiRequest.getDescription());
        p.setCallbackStatus(ConfigurationConstant.CALLBACK_STATUS_DEFAULT);
        return p;
    }

    /**
     * Updates the Payment entity after gateway response.
     * Keeps status Pending until callback/requery finalizes it.
     */
    private void updatePaymentEntity(Payment p, String decryptedResponse) {
        try {
            p.setStatus(String.valueOf(PaymentStatus.PENDING.getCode()));
            p.setResponseCode(ConfigurationConstant.RESPONSE_CODE_PENDING);
            p.setUpdatedAt(new Date());
            p.setCallbackStatus(ConfigurationConstant.CALLBACK_STATUS_DEFAULT);

            if (decryptedResponse != null && !decryptedResponse.isEmpty()) {
                JsonNode node = mapper.readTree(decryptedResponse);
                if (node.has("paymentId")) {
                    p.setGetepayTxnId(node.get("paymentId").asText());
                }
            }

            paymentRepo.save(p);

        } catch (Exception e) {
            log.error("Error updating Payment record for payment_id={}", p.getPaymentId(), e);
        }
    }
}
