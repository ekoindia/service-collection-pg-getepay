package in.getepay.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import in.getepay.dto.ApiCommonRequest;
import in.getepay.dto.ApiCommonResponse;
import in.getepay.model.ApiLog;
import in.getepay.repository.ApiLogRepository;
import in.getepay.service.PayService;
import in.getepay.util.ConfigurationConstant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

/**
 * REST controller that exposes the /pay endpoint for initiating payments.
 */
@RestController
@RequestMapping(ConfigurationConstant.PAY_BASE)
public class PayController {

    private static final Logger log = LoggerFactory.getLogger(PayController.class);

    private final PayService payService;
    private final ApiLogRepository apiLogRepository;
    private final ObjectMapper objectMapper;

    public PayController(PayService payService,
                         ApiLogRepository apiLogRepository,
                         ObjectMapper objectMapper) {
        this.payService = payService;
        this.apiLogRepository = apiLogRepository;
        this.objectMapper = objectMapper;
    }

    /**
     * Handles POST requests to initiate a new payment.
     */
    @PostMapping
    public ResponseEntity<ApiCommonResponse> create(@RequestBody ApiCommonRequest request) {
        String requestJson;
        ApiLog al = null;
        try {
            log.info("[{}] Incoming request: {}", ConfigurationConstant.PAY_BASE, request);

            // Serialize request for logging
            try {
                requestJson = objectMapper.writeValueAsString(request);
            } catch (Exception e) {
                requestJson = request.toString();
            }

            // Save API log with request
            al = new ApiLog(requestJson);
            if (request.getEkoTrxnid() != null) {
                al.setPaymentId(request.getEkoTrxnid()); // ✅ link log with paymentId
            }
            al.setCreatedAt(new Date());
            apiLogRepository.save(al);

            // Call service
            ApiCommonResponse response = payService.initiatePayment(request);
            log.info("[{}] Final response: {}", ConfigurationConstant.PAY_BASE, response);

            // Save response in log
            String responseString;
            try {
                responseString = objectMapper.writeValueAsString(response);
            } catch (Exception e) {
                responseString = response.toString();
            }
            al.setResponse(responseString);
            al.setResponseStatus(200);
            al.setUpdatedAt(new Date());
            apiLogRepository.save(al);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error processing payment request", e);

            ApiCommonResponse errorResponse = new ApiCommonResponse();
            errorResponse.setStatus(0);
            errorResponse.setMessage(ConfigurationConstant.ERR_PROCESSING_REQUEST + e.getMessage());

            if (al != null) {
                al.setResponse(errorResponse.toString());
                al.setResponseStatus(500);
                al.setUpdatedAt(new Date());
                apiLogRepository.save(al);
            }

            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
}
