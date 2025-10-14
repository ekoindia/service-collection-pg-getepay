/*
package in.getepay.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

*/
/**
 * Handles incoming POST requests containing transaction details
 * and redirects them as query parameters to an external redirect URL.
 *
 * <p>This controller is primarily used to convert JSON POST payloads into
 * query parameters appended to the configured redirect URL:
 * {@code https://ekoindia.github.io/redirect-hub/}</p>
 *
 * <p>Typical flow:</p>
 * <ol>
 *     <li>Receive POST JSON payload</li>
 *     <li>Extract required and optional fields</li>
 *     <li>Formulate a query string with URL-encoded parameters</li>
 *     <li>Send a GET request to the external redirect URL</li>
 *     <li>Return the HTML response from the redirect page</li>
 * </ol>
 *
 * Example input JSON:
 * <pre>
 * {
 *   "getepayTxnId": "22744131",
 *   "mid": "108",
 *   "txnAmount": "1.0",
 *   "txnStatus": "SUCCESS",
 *   "merchantOrderNo": "sd12121",
 *   "udf1": "1234567890",
 *   "udf2": "test@gmail.com",
 *   "udf3": "Test",
 *   "totalAmount": "3.36"
 * }
 * </pre>
 *
 * The resulting redirect URL would look like:
 * {@code https://ekoindia.github.io/redirect-hub/?getepayTxnId=22744131&mid=108&merchantOrderNo=sd12121&udf1=1234567890&paymentStatus=INITIATED&totalAmount=3.36}
 *
 * @author Getepay
 * @since 10+
 *//*

@RestController
@RequestMapping("/receive-post")
public class RedirectController {

    private static final Logger logger = LoggerFactory.getLogger(RedirectController.class);
    private final RestTemplate restTemplate = new RestTemplate();

    */
/**
     * Handles POST requests by converting JSON data into query parameters
     * and forwarding the request to the external redirect hub.
     *
     * @param body JSON payload containing transaction details
     * @return HTML response from the external redirect page, or an error message
     *//*

    @PostMapping
    public ResponseEntity<String> handlePost(@RequestBody Map<String, Object> body) {
        if (body == null || body.isEmpty()) {
            logger.warn("Received empty or null request body");
            return ResponseEntity.badRequest().body("Empty body");
        }

        logger.info("Received POST payload: {}", body);

        // Build query parameters dynamically
        Map<String, String> params = new LinkedHashMap<>();

        // Always include mandatory parameters
        if (body.get("totalAmount") != null) params.put("totalAmount", body.get("totalAmount").toString());
        if (body.get("getepayTxnId") != null) params.put("getepayTxnId", body.get("getepayTxnId").toString());
        if (body.get("mid") != null) params.put("mid", body.get("mid").toString());
        if (body.get("merchantOrderNo") != null) params.put("merchantOrderNo", body.get("merchantOrderNo").toString());

        // Optional UDFs
        for (int i = 1; i <= 3; i++) {
            Object udfVal = body.get("udf" + i);
            if (udfVal != null && !udfVal.toString().isEmpty()) {
                params.put("udf" + i, udfVal.toString());
            }
        }

        // Override paymentStatus
        String txnStatus = body.get("txnStatus") != null ? body.get("txnStatus").toString() : "";
        if ("FAIL".equalsIgnoreCase(txnStatus)) {
            params.put("paymentStatus", "FAIL");
        } else {
            params.put("paymentStatus", "INITIATED");
        }

        // Build query string
        StringBuilder query = new StringBuilder();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (query.length() > 0) query.append("&");
            try {
                query.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8.toString()))
                        .append("=")
                        .append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8.toString()));
            } catch (Exception e) {
                logger.error("Error encoding parameter: {}={}", entry.getKey(), entry.getValue(), e);
            }
        }

        String url = "https://ekoindia.github.io/redirect-hub/?" + query;

        logger.info("Constructed redirect URL: {}", url);

        // Make server-side GET request
        try {
            String responseBody = restTemplate.getForObject(url, String.class);
            logger.debug("Response from redirect hub: {}", responseBody);
            return ResponseEntity.ok()
                    .header("Content-Type", "text/html; charset=UTF-8")
                    .body(responseBody);
        } catch (Exception e) {
            logger.error("Error while calling redirect URL: {}", e.getMessage(), e);
            return ResponseEntity.status(500)
                    .body("Error hitting redirect URL: " + e.getMessage());
        }
    }
}
*/

package in.getepay.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Handles incoming POST requests containing transaction details
 * and redirects the browser to the return URL ('ru') with query parameters.
 */
@RestController
@RequestMapping("/receive-post")
public class RedirectController {

    private static final Logger logger = LoggerFactory.getLogger(RedirectController.class);
    private static final String DEFAULT_REDIRECT_URL = "https://ekoindia.github.io/redirect-hub/";

    @PostMapping(consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_FORM_URLENCODED_VALUE})
    public ResponseEntity<Void> handlePost(@RequestParam Map<String, String> formParams,
                                           @RequestBody(required = false) Map<String, Object> jsonBody) {

        // Merge JSON and form params
        Map<String, Object> body = new LinkedHashMap<>();
        if (jsonBody != null && !jsonBody.isEmpty()) {
            body.putAll(jsonBody);
        } else if (formParams != null && !formParams.isEmpty()) {
            body.putAll(formParams);
        }

        if (body.isEmpty()) {
            logger.warn("Empty request body");
            return ResponseEntity.badRequest().build();
        }

        logger.info("Received POST payload: {}", body);

        // Build query parameters
        Map<String, String> params = new LinkedHashMap<>();
        params.put("mid", body.getOrDefault("mid", "").toString());
        params.put("amount", body.getOrDefault("amount", "").toString());
        params.put("merchantTransactionId", body.getOrDefault("merchantTransactionId", "").toString());
        params.put("transactionDate", body.getOrDefault("transactionDate", "").toString());
        params.put("terminalId", body.getOrDefault("terminalId", "").toString());
        params.put("paymentMode", body.getOrDefault("paymentMode", "").toString());
        params.put("currency", body.getOrDefault("currency", "INR").toString());
        params.put("txnType", body.getOrDefault("txnType", "").toString());
        params.put("productType", body.getOrDefault("productType", "").toString());
        params.put("txnNote", body.getOrDefault("txnNote", "").toString());
        params.put("vpa", body.getOrDefault("vpa", "").toString());

        // Optional UDFs 1-10
        for (int i = 1; i <= 10; i++) {
            Object val = body.get("udf" + i);
            if (val != null && !val.toString().isEmpty()) {
                params.put("udf" + i, val.toString());
            }
        }

        // Determine redirect URL
        String redirectUrl = body.getOrDefault("ru", DEFAULT_REDIRECT_URL).toString();

        // Build query string
        StringBuilder query = new StringBuilder();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (query.length() > 0) query.append("&");
            try {
                query.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8))
                        .append("=")
                        .append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8));
            } catch (Exception e) {
                logger.error("Error encoding parameter: {}={}", entry.getKey(), entry.getValue(), e);
            }
        }

        String finalUrl = redirectUrl + (redirectUrl.contains("?") ? "&" : "?") + query;
        logger.info("Redirecting browser to URL: {}", finalUrl);

        // Redirect the browser using HTTP 302
        return ResponseEntity.status(302)
                .header("Location", finalUrl)
                .build();
    }
}
