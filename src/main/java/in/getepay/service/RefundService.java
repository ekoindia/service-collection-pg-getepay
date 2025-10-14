package in.getepay.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import in.getepay.dto.ApiCommonRequest;
import in.getepay.dto.ApiCommonResponse;
import in.getepay.model.ApiLog;
import in.getepay.model.Payment;
import in.getepay.repository.ApiLogRepository;
import in.getepay.repository.PaymentRepository;
import in.getepay.util.AesUtil;
import in.getepay.util.ConfigurationConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * Service responsible for handling Refund operations with Getepay.
 *
 * <p><b>Responsibilities:</b></p>
 * <ul>
 *   <li>Build encrypted refund request payload</li>
 *   <li>Send request to Getepay Refund API</li>
 *   <li>Decrypt and parse refund response</li>
 *   <li>Update {@link Payment} entity with refund info</li>
 *   <li>Log requests/responses in {@link ApiLog} for auditing</li>
 * </ul>
 *
 * <p>Configuration values are injected from <code>application.yml</code>
 * under the <code>getepay.*</code> namespace.</p>
 */
@Slf4j
@Service
public class RefundService {

    private final PaymentRepository paymentRepo;
    private final ApiLogRepository apiLogRepo;
    private final ObjectMapper mapper = new ObjectMapper();

    // === Injected from application.yml ===
    @Value("${GETEPAY_MID}")
    private String mid;

    @Value("${GETEPAY_TERMINAL_ID}")
    private String terminalId;

    @Value("${GETEPAY_AES_KEY}")
    private String aesKey;

    @Value("${GETEPAY_AES_IV}")
    private String aesIv;

    @Value("${GETEPAY_REFUND_URL}")
    private String refundUrl;

    @Value("${GETEPAY_CONNECTION_TIMEOUT:30000}")
    private int connectionTimeout;

    public RefundService(PaymentRepository paymentRepo, ApiLogRepository apiLogRepo) {
        this.paymentRepo = paymentRepo;
        this.apiLogRepo = apiLogRepo;
    }

    /**
     * Creates a configured {@link RestTemplate} with timeouts.
     */
    private RestTemplate restTemplate() {
        SimpleClientHttpRequestFactory f = new SimpleClientHttpRequestFactory();
        f.setConnectTimeout(connectionTimeout);
        f.setReadTimeout(connectionTimeout);
        return new RestTemplate(f);
    }

    /**
     * Core refund logic. Builds encrypted request, sends it, parses response,
     * updates {@link Payment}, and logs to {@link ApiLog}.
     */
    @Transactional
    public Map<String, Object> requestRefundByIds(String paymentId,
                                                  String getepayTxnId,
                                                  Double amount,
                                                  String description) throws Exception {

        Map<String, Object> output = new LinkedHashMap<>();
        output.put(ConfigurationConstant.FIELD_STATUS, ConfigurationConstant.RESPONSE_FAILED);

        // 1) Resolve Payment
        Payment p = null;
        if (paymentId != null && !paymentId.trim().isEmpty()) {
            p = paymentRepo.findByPaymentId(paymentId).orElse(null);
        }
        if (p == null && getepayTxnId != null && !getepayTxnId.trim().isEmpty()) {
            p = paymentRepo.findByGetepayTxnId(getepayTxnId).orElse(null);
        }
        if (p == null) {
            throw new IllegalArgumentException(ConfigurationConstant.MSG_REFUND_NOT_FOUND);
        }

        String resolvedPaymentId = (paymentId != null && !paymentId.trim().isEmpty())
                ? paymentId : p.getPaymentId();
        String resolvedGetepayTxnId = (getepayTxnId != null && !getepayTxnId.trim().isEmpty())
                ? getepayTxnId : p.getGetepayTxnId();

        if (resolvedGetepayTxnId == null || resolvedGetepayTxnId.trim().isEmpty()) {
            output.put(ConfigurationConstant.FIELD_MESSAGE, ConfigurationConstant.MSG_MISSING_TXN_ID);
            return output;
        }

        if (ConfigurationConstant.REFUND_INITIATED.equalsIgnoreCase(p.getStatus()) ||
                ConfigurationConstant.REFUND_SUCCESS.equalsIgnoreCase(p.getStatus())) {
            output.put(ConfigurationConstant.FIELD_MESSAGE, ConfigurationConstant.MSG_REFUND_DUPLICATE);
            return output;
        }

        // Mark Payment as refund initiated
        p.setStatus(ConfigurationConstant.REFUND_INITIATED);
        p.setRefundTid(UUID.randomUUID().toString().replaceAll("-", ""));
        p.setRemark("Refund initiated");
        p.setUpdatedAt(new Date());
        paymentRepo.save(p);

        // Build inner JSON
        Map<String, Object> inner = new LinkedHashMap<>();
        inner.put(ConfigurationConstant.FIELD_MID, mid);
        inner.put(ConfigurationConstant.FIELD_TERMINAL_ID, terminalId);
        inner.put("transactionId", resolvedGetepayTxnId);
        inner.put(ConfigurationConstant.FIELD_REFUND_REFNO, resolvedPaymentId);
        inner.put(ConfigurationConstant.FIELD_AMOUNT, amount == null ? "" : String.format("%.2f", amount));
        inner.put(ConfigurationConstant.FIELD_DESCRIPTION, description);

        String innerJson = mapper.writeValueAsString(inner);
        String hex = AesUtil.encryptHex(innerJson, aesKey, aesIv);
        log.info("[REFUND] PaymentId={} Inner JSON={}, Encrypted HEX={}", resolvedPaymentId, innerJson, hex);

        // Build outer request
        Map<String, Object> outer = new LinkedHashMap<>();
        outer.put(ConfigurationConstant.FIELD_MID, mid);
        outer.put(ConfigurationConstant.FIELD_TERMINAL_ID, terminalId);
        outer.put(ConfigurationConstant.FIELD_REQ, hex);

        String outerJson = mapper.writeValueAsString(outer);

        // Log request
        ApiLog al = new ApiLog(outerJson);
        al.setPaymentId(resolvedPaymentId);
        al.setCreatedAt(new Date());
        apiLogRepo.save(al);

        // Send HTTP POST
        ResponseEntity<String> resp;
        String body;
        int code;
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            resp = restTemplate().postForEntity(refundUrl, new HttpEntity<>(outerJson, headers), String.class);
            code = resp.getStatusCodeValue();
            body = resp.getBody();

            log.info("[REFUND] API response status={}, body={}", code, body);

            al.setResponseStatus(code);
            al.setResponse(body);
            al.setUpdatedAt(new Date());
            apiLogRepo.save(al);

        } catch (Exception ex) {
            log.error("[REFUND] HTTP error for txnId={}", resolvedGetepayTxnId, ex);
            p.setStatus(ConfigurationConstant.REFUND_FAILED);
            p.setRemark(ConfigurationConstant.MSG_HTTP_ERROR + ex.getMessage());
            paymentRepo.save(p);
            output.put(ConfigurationConstant.FIELD_MESSAGE, ConfigurationConstant.MSG_HTTP_ERROR + ex.getMessage());
            return output;
        }

        // Parse response
        if (body != null && !body.trim().isEmpty()) {
            JsonNode node = mapper.readTree(body);
            String status = node.path(ConfigurationConstant.FIELD_STATUS).asText(null);
            String message = node.path(ConfigurationConstant.FIELD_MESSAGE).asText(null);
            String resEnc = node.path(ConfigurationConstant.FIELD_RESPONSE).asText(null);

            output.put(ConfigurationConstant.FIELD_STATUS, status);
            output.put(ConfigurationConstant.FIELD_MESSAGE, message);

            if (resEnc != null && !resEnc.isEmpty()) {
                try {
                    String dec = AesUtil.decryptHex(resEnc, aesKey, aesIv);
                    log.info("[REFUND] Decrypted response: {}", dec);

                    JsonNode d = mapper.readTree(dec);
                    Map<String, Object> respMap = new LinkedHashMap<>();
                    if (d.has("refundId")) respMap.put("refundId", d.get("refundId").asText());
                    if (d.has("refundRefNo")) respMap.put("refundRefNo", d.get("refundRefNo").asText());
                    if (d.has("amount")) respMap.put("amount", d.get("amount").asText());
                    if (d.has("description")) respMap.put("description", d.get("description").asText());
                    if (d.has("transactionId")) respMap.put("transactionId", d.get("transactionId").asText());
                    output.put("response", respMap);

                    if (ConfigurationConstant.RESPONSE_SUCCESS.equalsIgnoreCase(status)) {
                        p.setStatus(ConfigurationConstant.REFUND_SUCCESS);
                    } else {
                        p.setStatus(ConfigurationConstant.REFUND_FAILED);
                    }
                    p.setRemark("Refund processed: " + message);
                    paymentRepo.save(p);

                } catch (Exception dex) {
                    log.error("[REFUND] Decrypt error for txnId={}", resolvedGetepayTxnId, dex);
                    p.setStatus(ConfigurationConstant.REFUND_FAILED);
                    p.setRemark(ConfigurationConstant.MSG_PARSE_ERROR + dex.getMessage());
                    paymentRepo.save(p);
                    output.put(ConfigurationConstant.FIELD_MESSAGE,
                            ConfigurationConstant.MSG_PARSE_ERROR + dex.getMessage());
                }
            } else {
                p.setStatus(ConfigurationConstant.REFUND_FAILED);
                p.setRemark("Refund failed - empty encrypted response");
                paymentRepo.save(p);
            }
        } else {
            p.setStatus(ConfigurationConstant.REFUND_FAILED);
            p.setRemark("Refund failed - empty body");
            paymentRepo.save(p);
        }

        return output;
    }

    // === Overloads for different refund entry points ===

    public Map<String, Object> requestRefund(String identifier,
                                             String refundRefNo,
                                             Double amount,
                                             String description) throws Exception {
        String paymentId = (refundRefNo != null && !refundRefNo.trim().isEmpty()) ? refundRefNo : null;
        String getepayTxnId = identifier;

        if ((getepayTxnId == null || getepayTxnId.isEmpty()) && paymentId != null) {
            getepayTxnId = paymentRepo.findByPaymentId(paymentId).map(Payment::getGetepayTxnId).orElse(null);
        } else if ((paymentId == null || paymentId.isEmpty()) && getepayTxnId != null) {
            paymentId = paymentRepo.findByGetepayTxnId(getepayTxnId).map(Payment::getPaymentId).orElse(null);
        }

        return requestRefundByIds(paymentId, getepayTxnId, amount, description);
    }

    public ApiCommonResponse requestRefund(ApiCommonRequest apiReq) throws Exception {
        String paymentId = apiReq.getEkoTrxnid();
        String getepayTxnId = apiReq.getReferenceID();

        if ((paymentId == null || paymentId.isEmpty()) &&
                (getepayTxnId == null || getepayTxnId.isEmpty())) {
            ApiCommonResponse err = new ApiCommonResponse();
            err.setStatus(0);
            err.setMessage(ConfigurationConstant.MSG_MISSING_TXN_ID);
            return err;
        }

        Double amount = apiReq.getAmount() != null ? Double.valueOf(apiReq.getAmount()) : 0.00;
        String description = apiReq.getDescription();

        Map<String, Object> raw = requestRefundByIds(paymentId, getepayTxnId, amount, description);

        ApiCommonResponse out = new ApiCommonResponse();
        out.setStatus(ConfigurationConstant.RESPONSE_SUCCESS.equalsIgnoreCase(
                String.valueOf(raw.get(ConfigurationConstant.FIELD_STATUS))) ? 1 : 0);
        out.setMessage(String.valueOf(raw.getOrDefault(ConfigurationConstant.FIELD_MESSAGE,
                raw.get(ConfigurationConstant.FIELD_STATUS))));
        if (raw.get("response") != null) {
            out.setDescription(mapper.writeValueAsString(raw.get("response")));
        }
        return out;
    }
}
