package in.getepay.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import in.getepay.dto.ApiCommonRequest;
import in.getepay.dto.ApiCommonResponse;
import in.getepay.model.ApiLog;
import in.getepay.repository.ApiLogRepository;
import in.getepay.repository.PaymentRepository;
import in.getepay.service.RefundService;
import in.getepay.util.ConfigurationConstant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * REST controller for handling refund requests.
 */
@RestController
@RequestMapping(ConfigurationConstant.REFUND_BASE)
public class RefundController {
    private static final Logger log = LoggerFactory.getLogger(RefundController.class);

    private final RefundService refundService;
    private final PaymentRepository paymentRepo;
    private final ApiLogRepository apiLogRepository;
    private final ObjectMapper objectMapper;

    public RefundController(RefundService refundService,
                            PaymentRepository paymentRepo,
                            ApiLogRepository apiLogRepository,
                            ObjectMapper objectMapper) {
        this.refundService = refundService;
        this.paymentRepo = paymentRepo;
        this.apiLogRepository = apiLogRepository;
        this.objectMapper = objectMapper;
    }

    /**
     * Legacy refund endpoint.
     */
    @PostMapping
    public ResponseEntity<?> refund(@RequestBody Map<String, Object> body) {
        String requestJson;
        ApiLog al = null;
        try {
            requestJson = objectMapper.writeValueAsString(body);
        } catch (Exception e) {
            requestJson = body.toString();
        }

        try {
            String paymentId   = body.getOrDefault(ConfigurationConstant.FIELD_PAYMENT_ID, "").toString().trim();
            String refundRefNo = body.getOrDefault(ConfigurationConstant.FIELD_REFUND_REFNO, "").toString().trim();
            Double amount      = Double.valueOf(body.getOrDefault(ConfigurationConstant.FIELD_AMOUNT, "0").toString());
            String description = body.getOrDefault(ConfigurationConstant.FIELD_DESCRIPTION, "Refund").toString();

            // Mark payment as REFUND_PENDING
            if (!paymentId.isEmpty()) {
                paymentRepo.findByPaymentId(paymentId).ifPresent(p -> {
                    p.setStatus(ConfigurationConstant.STATUS_REFUND_PENDING);
                    p.setUpdatedAt(new Date());
                    paymentRepo.save(p);
                });
            }

            // Log request
            al = new ApiLog(requestJson);
            al.setPaymentId(paymentId);
            al.setCreatedAt(new Date());
            apiLogRepository.save(al);

            // Process refund
            Map<String, Object> res = refundService.requestRefund(
                    paymentId.isEmpty() ? refundRefNo : paymentId,
                    refundRefNo, amount, description
            );

            // Log response
            String respJson;
            try {
                respJson = objectMapper.writeValueAsString(res);
            } catch (Exception e) {
                respJson = res.toString();
            }
            al.setResponse(respJson);
            al.setResponseStatus(200);
            al.setUpdatedAt(new Date());
            apiLogRepository.save(al);

            return ResponseEntity.ok(res);

        } catch (Exception e) {
            log.error(ConfigurationConstant.ERR_REFUND_PROCESSING, e);
            Map<String, Object> err = new HashMap<>();
            err.put(ConfigurationConstant.FIELD_STATUS, ConfigurationConstant.STATUS_FAILED);
            err.put(ConfigurationConstant.FIELD_MESSAGE, e.getMessage());

            if (al != null) {
                al.setResponse(err.toString());
                al.setResponseStatus(500);
                al.setUpdatedAt(new Date());
                apiLogRepository.save(al);
            }

            return ResponseEntity.badRequest().body(err);
        }
    }

    /**
     * New-style endpoint that accepts ApiCommonRequest.
     */
    @PostMapping(ConfigurationConstant.REFUND_COMMON)
    public ResponseEntity<ApiCommonResponse> refundCommon(@RequestBody ApiCommonRequest apiReq) {
        String requestJson;
        ApiLog al = null;
        try {
            requestJson = objectMapper.writeValueAsString(apiReq);
        } catch (Exception e) {
            requestJson = apiReq.toString();
        }

        try {
            // Log request
            al = new ApiLog(requestJson);
            al.setPaymentId(apiReq.getReferenceID()); // link if available
            al.setCreatedAt(new Date());
            apiLogRepository.save(al);

            // Process refund
            ApiCommonResponse resp = refundService.requestRefund(apiReq);

            // Log response
            String respJson;
            try {
                respJson = objectMapper.writeValueAsString(resp);
            } catch (Exception e) {
                respJson = resp.toString();
            }
            al.setResponse(respJson);
            al.setResponseStatus(200);
            al.setUpdatedAt(new Date());
            apiLogRepository.save(al);

            return ResponseEntity.ok(resp);

        } catch (Exception e) {
            log.error(ConfigurationConstant.ERR_REFUND_COMMON, e);
            ApiCommonResponse err = new ApiCommonResponse();
            err.setStatus(0);
            err.setMessage(ConfigurationConstant.ERR_PROCESSING_REQUEST + e.getMessage());

            if (al != null) {
                al.setResponse(err.toString());
                al.setResponseStatus(500);
                al.setUpdatedAt(new Date());
                apiLogRepository.save(al);
            }

            return ResponseEntity.badRequest().body(err);
        }
    }
}
