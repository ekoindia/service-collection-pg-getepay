package in.getepay.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import in.getepay.model.ApiLog;
import in.getepay.model.Payment;
import in.getepay.repository.ApiLogRepository;
import in.getepay.repository.PaymentRepository;
import in.getepay.service.ResponseCodeService;
import in.getepay.util.ConfigurationConstant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * Callback endpoint for payment/refund notifications.
 *
 * Supports both:
 *  - application/json  (request body -> Map via @RequestBody)
 *  - application/x-www-form-urlencoded (form -> MultiValueMap via @RequestParam)
 *
 * Both flows normalize into a Map<String,Object> and call the same processing logic.
 */
@RestController
@RequestMapping(ConfigurationConstant.CALLBACK_BASE)
public class CallbackController {

    private static final Logger log = LoggerFactory.getLogger(CallbackController.class);

    private final ApiLogRepository apiLogRepository;
    private final PaymentRepository paymentRepository;
    private final ResponseCodeService responseCodeService;
    private final ObjectMapper mapper = new ObjectMapper();

    public CallbackController(ApiLogRepository apiLogRepository,
                              PaymentRepository paymentRepository,
                              ResponseCodeService responseCodeService) {
        this.apiLogRepository = apiLogRepository;
        this.paymentRepository = paymentRepository;
        this.responseCodeService = responseCodeService;
    }

    /**
     * Handle JSON callbacks.
     */
    @PostMapping(value = ConfigurationConstant.CALLBACK_PAYMENT,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> handleJsonCallback(@RequestBody Map<String, Object> body) {
        log.info("[Callback][json] Received payload: {}", body);
        return handleCallbackInternal(body);
    }

    /**
     * Handle x-www-form-urlencoded callbacks.
     * Spring binds form fields into a MultiValueMap. Convert to Map<String,Object> (single-value).
     */
    @PostMapping(value = ConfigurationConstant.CALLBACK_PAYMENT,
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> handleFormCallback(@RequestParam MultiValueMap<String, String> form) {
        // convert to Map<String,Object> picking the first value for each key
        Map<String, Object> body = new LinkedHashMap<>();
        for (Map.Entry<String, List<String>> e : form.entrySet()) {
            List<String> vals = e.getValue();
            if (vals == null || vals.isEmpty()) {
                body.put(e.getKey(), "");
            } else if (vals.size() == 1) {
                body.put(e.getKey(), vals.get(0));
            } else {
                // multiple values for same key -> keep list
                body.put(e.getKey(), new ArrayList<>(vals));
            }
        }
        log.info("[Callback][form] Converted form payload: {}", body);
        return handleCallbackInternal(body);
    }

    /**
     * Shared processing logic for both JSON and form payloads.
     * Serializes, persists ApiLog, updates Payment if possible, and returns appropriate response.
     */
    private ResponseEntity<?> handleCallbackInternal(Map<String, Object> body) {
        // Serialize the request (best-effort)
        String requestJson;
        try {
            requestJson = mapper.writeValueAsString(body);
        } catch (Exception e) {
            requestJson = String.valueOf(body);
        }

        // Create initial ApiLog (persist early)
        ApiLog apiLog = new ApiLog(requestJson);
        // best-effort set paymentId if we can derive one (helps searching logs)
        String derivedPaymentId = firstNonEmpty(body,
                "getepayTxnId", "merchantOrderNo", "custRefNo", ConfigurationConstant.FIELD_PAYMENT_ID);
        if (!derivedPaymentId.isEmpty()) {
            try {
                apiLog.setPaymentId(derivedPaymentId);
            } catch (Exception ignored) {}
        }
        apiLog.setCreatedAt(new Date());
        apiLogRepository.save(apiLog);

        // Extract canonical values
        String paymentId = firstNonEmpty(body,
                "getepayTxnId", "merchantOrderNo", "custRefNo", ConfigurationConstant.FIELD_PAYMENT_ID);

        String responseCodeRaw = firstNonEmpty(body,
                "txnStatus", "paymentStatus", "status", "message");

        String refundTid = firstNonEmpty(body, "settlementRefNo", "refundTid");
        if (refundTid.isEmpty()) refundTid = null;

        int mappedStatus = responseCodeService.mapStatus(responseCodeRaw);

        try {
            // Do transactional update of payment and update apiLog afterwards
            processPaymentUpdate(paymentId, responseCodeRaw, mappedStatus, refundTid);

            // finalize apiLog success
            apiLog.setResponse(ConfigurationConstant.RESPONSE_OK);
            apiLog.setResponseStatus(200);
            apiLog.setUpdatedAt(new Date());
            apiLogRepository.save(apiLog);

            // return the incoming body to caller (same behavior as before)
            return ResponseEntity.ok(body);

        } catch (Exception ex) {
            log.error("[Callback] Error processing callback for paymentId={}, error={}", paymentId, ex.getMessage(), ex);

            apiLog.setResponse(ConfigurationConstant.RESPONSE_ERROR_PREFIX + ex.getMessage());
            apiLog.setResponseStatus(ConfigurationConstant.RESPONSE_STATUS_ERROR);
            apiLog.setUpdatedAt(new Date());
            apiLogRepository.save(apiLog);

            return ResponseEntity.status(500).body(Map.of("error", "processing_failed"));
        }
    }

    /**
     * Helper: returns the first non-empty string for the given keys in the incoming body.
     */
    private static String firstNonEmpty(Map<String, Object> body, String... keys) {
        for (String k : keys) {
            if (k == null) continue;
            if (body.containsKey(k) && body.get(k) != null) {
                String s = String.valueOf(body.get(k)).trim();
                if (!s.isEmpty() && !"null".equalsIgnoreCase(s)) return s;
            }
            // also try lowercased key (some form send lower-case keys)
            String low = k == null ? null : k.toLowerCase(Locale.ROOT);
            if (low != null && body.containsKey(low) && body.get(low) != null) {
                String s = String.valueOf(body.get(low)).trim();
                if (!s.isEmpty() && !"null".equalsIgnoreCase(s)) return s;
            }
        }
        return "";
    }

    /**
     * Transactional small method that finds and updates the Payment if present.
     */
    @Transactional
    public void processPaymentUpdate(String paymentId,
                                     String responseCodeRaw,
                                     int mappedStatus,
                                     String refundTid) {

        if (paymentId == null || paymentId.isEmpty()) {
            log.warn("[Callback] No paymentId found in payload; skipping Payment update. responseCode={}", responseCodeRaw);
            return;
        }

        Optional<Payment> opt = paymentRepository.findByPaymentId(paymentId);
        if (!opt.isPresent()) {
            // try alternate lookup by getepayTxnId (some flows set getepayTxnId separately)
            opt = paymentRepository.findByGetepayTxnId(paymentId);
        }

        if (!opt.isPresent()) {
            log.warn("[Callback] Payment record not found for id={}", paymentId);
            return;
        }

        Payment p = opt.get();

        // Idempotency: if status & responseCode already identical, skip update
        boolean sameStatus = String.valueOf(mappedStatus).equals(String.valueOf(p.getStatus()));
        boolean sameResponseCode = responseCodeRaw != null && responseCodeRaw.equals(p.getResponseCode());
        if (sameStatus && sameResponseCode) {
            log.debug("[Callback] Idempotent callback for paymentId={}, no DB update needed", paymentId);
            return;
        }

        // Update a few core fields only (safe, minimal)
        p.setResponseCode(responseCodeRaw);
        p.setStatus(String.valueOf(mappedStatus));
        if (refundTid != null && !refundTid.isEmpty()) {
            p.setRefundTid(refundTid);
        }
        p.setUpdatedAt(new Date());

        paymentRepository.save(p);

        log.info("[Callback] Updated Payment id={}, mappedStatus={}, responseCode={}", paymentId, mappedStatus, responseCodeRaw);
    }
}
