package in.getepay.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import in.getepay.model.ApiLog;
import in.getepay.repository.ApiLogRepository;
import in.getepay.util.ConfigurationConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

/**
 * WebhookService
 *
 * - post(url, body, contentType, maxAttempts): synchronous POST (used by jobs)
 * - dispatch(url, payload): asynchronous fire-and-forget (used by controllers)
 *
 * Implementation notes:
 * - Pool and limits are configured in application.yml via getepay.webhook.* values.
 * - PostConstruct initializes the pool AFTER @Value fields are injected to avoid constructor-time issues.
 * - Uses Apache HttpClient + EntityUtils (Java 8 compatible).
 */
@Slf4j
@Service
public class WebhookService {

    private final ObjectMapper mapper = new ObjectMapper();
    private final ApiLogRepository apiLogRepository;

    // timeouts and retry settings
    @Value("${getepay.webhook-timeout:15000}")
    private int webhookTimeout;

    @Value("${getepay.webhook-connection-request-timeout:5000}")
    private int connectionRequestTimeout;

    @Value("${getepay.webhook-retry-enabled:1}")
    private int webhookRetryEnabled;

    @Value("${getepay.webhook-default-max-attempts:3}")
    private int defaultMaxAttempts;

    // pool settings
    @Value("${getepay.webhook.pool.max-total:50}")
    private int poolMaxTotal;

    @Value("${getepay.webhook.pool.default-max-per-route:20}")
    private int poolDefaultMaxPerRoute;

    private CloseableHttpClient httpClient;
    private PoolingHttpClientConnectionManager connManager;

    public WebhookService(ApiLogRepository apiLogRepository) {
        this.apiLogRepository = apiLogRepository;
        // don't init HTTP client here because @Value fields aren't populated yet
    }

    @PostConstruct
    public void initHttpClient() {
        // make sure we have sensible positive defaults
        int maxTotal = (poolMaxTotal > 0) ? poolMaxTotal : 50;
        int perRoute = (poolDefaultMaxPerRoute > 0) ? poolDefaultMaxPerRoute : Math.min(20, maxTotal);

        connManager = new PoolingHttpClientConnectionManager();
        connManager.setMaxTotal(maxTotal);
        connManager.setDefaultMaxPerRoute(perRoute);

        // build client
        httpClient = HttpClients.custom()
                .setConnectionManager(connManager)
                .evictExpiredConnections()
                .disableAutomaticRetries()
                .build();

        log.info("[WEBHOOK] HTTP client initialized (poolTotal={}, perRoute={})", maxTotal, perRoute);
    }

    @PreDestroy
    public void shutdown() {
        try {
            if (httpClient != null) httpClient.close();
        } catch (IOException e) {
            log.warn("[WEBHOOK] Error closing httpClient: {}", e.getMessage(), e);
        }
        if (connManager != null) connManager.shutdown();
    }

    public static class SendResult {
        public final boolean success;
        public final int httpStatus;
        public final String responseBody;
        public final String message;

        public SendResult(boolean success, int httpStatus, String responseBody, String message) {
            this.success = success;
            this.httpStatus = httpStatus;
            this.responseBody = responseBody;
            this.message = message;
        }
    }

    /**
     * Synchronous POST with retry/backoff.
     *
     * @param url         destination URL
     * @param body        request body (JSON string or urlencoded string)
     * @param contentType content type (e.g. "application/json" or "application/x-www-form-urlencoded")
     * @param maxAttempts if <=0, fallback to configuration default
     * @return SendResult
     */
    public SendResult post(String url, String body, String contentType, int maxAttempts) {
        if (maxAttempts <= 0) {
            maxAttempts = (webhookRetryEnabled == 1) ? defaultMaxAttempts : 1;
        }

        // create initial ApiLog entry (request)
        ApiLog apiLog = new ApiLog(body == null ? "" : body);
        apiLog.setCreatedAt(new Date());
        try {
            apiLogRepository.save(apiLog);
        } catch (Exception e) {
            log.warn("[WEBHOOK] failed to persist initial ApiLog: {}", e.getMessage());
        }

        Exception lastEx = null;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            RequestConfigBuilder requestConfigBuilder = new RequestConfigBuilder(webhookTimeout, connectionRequestTimeout);
            HttpPost post = new HttpPost(url);
            post.setConfig(requestConfigBuilder.build());
            post.setHeader("User-Agent", "getepay-webhook-client/1.0");
            post.setHeader("Accept", "*/*");

            String ct = (contentType != null && !contentType.trim().isEmpty()) ? contentType.trim() : "application/json";
            post.setHeader("Content-Type", ct);

            try {
                ContentType contentTypeObj = ContentType.create(ct, StandardCharsets.UTF_8);
                StringEntity entity = new StringEntity(body == null ? "" : body, contentTypeObj);
                post.setEntity(entity);

                try (CloseableHttpResponse resp = httpClient.execute(post)) {
                    int status = resp.getStatusLine().getStatusCode();
                    String respBody = null;
                    if (resp.getEntity() != null) {
                        respBody = EntityUtils.toString(resp.getEntity(), StandardCharsets.UTF_8);
                    }

                    log.info("[WEBHOOK] POST {} -> status={}, attempt={}", url, status, attempt);

                    // update ApiLog
                    try {
                        apiLog.setResponse(respBody == null ? ConfigurationConstant.RESPONSE_NO_BODY : respBody);
                        apiLog.setResponseStatus(status);
                        apiLog.setUpdatedAt(new Date());
                        apiLogRepository.save(apiLog);
                    } catch (Exception e) {
                        log.warn("[WEBHOOK] failed to update ApiLog: {}", e.getMessage());
                    }

                    boolean success = (status >= 200 && status < 300);
                    if (success) {
                        return new SendResult(true, status, respBody, "OK");
                    } else {
                        lastEx = new RuntimeException("HTTP " + status);
                        // if we will retry, sleep then continue
                        if (attempt < maxAttempts) sleepBackoff(attempt);
                    }
                }
            } catch (Exception ex) {
                lastEx = ex;
                log.error("[WEBHOOK] Exception posting to {} (attempt={}): {}", url, attempt, ex.getMessage());
                try {
                    apiLog.setResponse(ConfigurationConstant.RESPONSE_ERROR_PREFIX + ex.getMessage());
                    apiLog.setResponseStatus(ConfigurationConstant.RESPONSE_STATUS_ERROR);
                    apiLog.setUpdatedAt(new Date());
                    apiLogRepository.save(apiLog);
                } catch (Exception e) {
                    log.warn("[WEBHOOK] failed to persist ApiLog after exception: {}", e.getMessage());
                }
                if (attempt < maxAttempts) sleepBackoff(attempt);
            }
        }

        String msg = lastEx != null ? lastEx.getMessage() : "All attempts failed";
        return new SendResult(false, ConfigurationConstant.RESPONSE_STATUS_ERROR, apiLog.getResponse(), msg);
    }

    private void sleepBackoff(int attempt) {
        try {
            // exponential-ish backoff, bounded
            long delay = Math.min(30_000L, (long) Math.pow(2, Math.max(0, attempt - 1)) * 1000L);
            Thread.sleep(delay);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Asynchronous dispatch - used by controllers. Serializes payload to JSON and calls post(...).
     */
    @Async
    public void dispatch(String url, Map<String, Object> payload) {
        String payloadStr;
        try {
            payloadStr = mapper.writeValueAsString(payload);
        } catch (Exception e) {
            payloadStr = String.valueOf(payload);
        }

        try {
            // create ApiLog for this dispatch
            ApiLog apiLog = new ApiLog(payloadStr);
            apiLog.setCreatedAt(new Date());
            apiLogRepository.save(apiLog);
        } catch (Exception e) {
            log.warn("[WEBHOOK] failed to persist ApiLog before async dispatch: {}", e.getMessage());
        }

        int attempts = (webhookRetryEnabled == 1) ? defaultMaxAttempts : 1;
        try {
            SendResult r = post(url, payloadStr, "application/json", attempts);
            log.info("[WEBHOOK] Async dispatch finished -> success={}, status={}", r.success, r.httpStatus);
        } catch (Exception e) {
            log.error("[WEBHOOK] Async dispatch error: {}", e.getMessage(), e);
        }
    }

    // small helper class to build RequestConfig (keeps imports minimal)
    private static class RequestConfigBuilder {
        private final int socketTimeout;
        private final int connectionRequestTimeout;

        RequestConfigBuilder(int socketTimeout, int connectionRequestTimeout) {
            this.socketTimeout = socketTimeout;
            this.connectionRequestTimeout = connectionRequestTimeout;
        }

        org.apache.http.client.config.RequestConfig build() {
            return org.apache.http.client.config.RequestConfig.custom()
                    .setSocketTimeout(socketTimeout)
                    .setConnectTimeout(socketTimeout)
                    .setConnectionRequestTimeout(connectionRequestTimeout)
                    .build();
        }
    }
}
