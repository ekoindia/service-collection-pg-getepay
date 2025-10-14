package in.getepay.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import in.getepay.dto.RequeryRequest;
import in.getepay.dto.RequeryResponse;
import in.getepay.model.ApiLog;
import in.getepay.model.Payment;
import in.getepay.repository.ApiLogRepository;
import in.getepay.repository.PaymentRepository;
import in.getepay.util.AesUtil;
import in.getepay.util.ConfigurationConstant;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * RequeryService with doRequery(...) and requeryAndUpdate(...) for job usage.
 */
@Slf4j
@Service
public class RequeryService {

    private final PaymentRepository paymentRepo;
    private final ApiLogRepository apiLogRepo;
    private final ResponseCodeService responseCodeService;
    private final ObjectMapper mapper = new ObjectMapper();

    @Value("${getepay.mid}")
    private String mid;

    @Value("${getepay.terminal-id}")
    private String terminalId;

    @Value("${getepay.aes-key}")
    private String aesKey;

    @Value("${getepay.aes-iv}")
    private String aesIv;

    @Value("${getepay.requery-url}")
    private String requeryUrl;

    @Value("${getepay.connection-timeout:30000}")
    private int connectionTimeout;

    public RequeryService(PaymentRepository paymentRepo,
                          ApiLogRepository apiLogRepo,
                          ResponseCodeService responseCodeService) {
        this.paymentRepo = paymentRepo;
        this.apiLogRepo = apiLogRepo;
        this.responseCodeService = responseCodeService;
    }

    private RestTemplate restTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectionTimeout);
        factory.setReadTimeout(connectionTimeout);
        return new RestTemplate(factory);
    }

    /**
     * Performs a single requery call for a given {@link Payment}.
     */
    public RequeryResponse doRequery(Payment payment) throws Exception {
        RequeryRequest inner = new RequeryRequest();
        inner.setMid(mid);
        inner.setTerminalId(terminalId);
        inner.setPaymentId(payment.getGetepayTxnId());
        inner.setReferenceNo(payment.getPaymentId());
        inner.setStatus(payment.getResponseCode());

        String innerJson = mapper.writeValueAsString(inner);
        String hex = AesUtil.encryptHex(innerJson, aesKey, aesIv);

        log.info("[{}] PaymentId={} Inner JSON: {}", ConfigurationConstant.REQUERY_ENDPOINT,
                payment.getPaymentId(), innerJson);

        Map<String, Object> outer = new LinkedHashMap<>();
        outer.put(ConfigurationConstant.FIELD_MID, mid);
        outer.put(ConfigurationConstant.FIELD_TERMINAL_ID, terminalId);
        outer.put(ConfigurationConstant.FIELD_REQ, hex);

        String outerJson = mapper.writeValueAsString(outer);

        // Log request
        ApiLog logEntry = new ApiLog(outerJson);
        logEntry.setPaymentId(payment.getPaymentId());
        logEntry.setCreatedAt(new Date());
        apiLogRepo.save(logEntry);

        // HTTP call
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        ResponseEntity<String> resp = restTemplate().postForEntity(requeryUrl, new HttpEntity<>(outerJson, headers), String.class);
        int statusCode = resp.getStatusCodeValue();
        String body = resp.getBody();

        log.info("[{}] PaymentId={} API status={}, body={}", ConfigurationConstant.REQUERY_ENDPOINT,
                payment.getPaymentId(), statusCode, body);

        // Update ApiLog
        logEntry.setResponseStatus(statusCode);
        logEntry.setResponse(body);
        logEntry.setUpdatedAt(new Date());
        apiLogRepo.save(logEntry);

        // Build response
        RequeryResponse requeryResponse = new RequeryResponse();
        requeryResponse.setStatus(ConfigurationConstant.RESPONSE_FAILED);
        requeryResponse.setMessage(ConfigurationConstant.MSG_REQUERY_UNABLE_FETCH);

        if (body != null && !body.isEmpty()) {
            JsonNode node = mapper.readTree(body);
            String status = node.path(ConfigurationConstant.FIELD_STATUS).asText(null);
            String message = node.path(ConfigurationConstant.FIELD_MESSAGE).asText(null);
            String resEnc = node.path(ConfigurationConstant.FIELD_RESPONSE).asText(null);

            requeryResponse.setMid(node.path(ConfigurationConstant.FIELD_MID).asText(null));
            requeryResponse.setTerminalId(node.path(ConfigurationConstant.FIELD_TERMINAL_ID).asText(null));
            requeryResponse.setStatus(status);
            requeryResponse.setMessage(message);

            if (resEnc != null && !resEnc.isEmpty()) {
                String decrypted = AesUtil.decryptHex(resEnc, aesKey, aesIv);
                log.info("[{}] PaymentId={} Decrypted response: {}", ConfigurationConstant.REQUERY_ENDPOINT,
                        payment.getPaymentId(), decrypted);

                Map<String, Object> resMap = mapper.readValue(decrypted, Map.class);
                requeryResponse.setResponse(resMap);

                if (resMap.containsKey(ConfigurationConstant.FIELD_TXN_STATUS)) {
                    String txnStatus = String.valueOf(resMap.get(ConfigurationConstant.FIELD_TXN_STATUS));
                    int mappedStatus = responseCodeService.mapStatus(txnStatus);
                    payment.setStatus(String.valueOf(mappedStatus));
                }

                if (resMap.containsKey(ConfigurationConstant.FIELD_REFUND_STATUS)) {
                    payment.setRemark(ConfigurationConstant.MSG_REFUND_PREFIX +
                            String.valueOf(resMap.get(ConfigurationConstant.FIELD_REFUND_STATUS)));
                }

                payment.setResponseCode(status);
                payment.setUpdatedAt(new Date());
                paymentRepo.save(payment);
            }
        }

        return requeryResponse;
    }

    /**
     * Adapter method for jobs: requery and update Payment record; job can call this directly.
     */
    public void requeryAndUpdate(Payment payment) {
        try {
            RequeryResponse resp = doRequery(payment);
            // optional: you can persist job-level logs or post-notifications here
        } catch (Exception e) {
            log.error("[{}] Error requerying paymentId={}: {}", ConfigurationConstant.REQUERY_ENDPOINT, payment.getPaymentId(), e.getMessage(), e);
        }
    }

    /**
     * Requery all pending payments (used by controllers or scheduled tasks).
     */
    public List<RequeryResponse> requeryPendingTransactions() {
        List<Payment> pendings = paymentRepo.findByStatus(String.valueOf(ConfigurationConstant.STATUS_PENDING));
        List<RequeryResponse> responses = new ArrayList<>();
        for (Payment p : pendings) {
            try {
                RequeryResponse resp = doRequery(p);
                responses.add(resp);
            } catch (Exception e) {
                log.error("[{}] Error during requery for paymentId={}", ConfigurationConstant.REQUERY_ENDPOINT, p.getPaymentId(), e);
            }
        }
        return responses;
    }
}
