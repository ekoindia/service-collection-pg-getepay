package in.getepay.scheduler;

import in.getepay.util.ConfigurationConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Scheduler for retrying failed webhook deliveries.
 *
 * <p>Reads the <code>getepay.webhook-retry-enabled</code> flag from
 * <code>application.yml</code>. If enabled, it periodically triggers
 * retry logic (to be implemented).</p>
 */
@Slf4j
@Component
public class WebhookRetryScheduler {

    @Value("${GETEPAY_WEBHOOK_RETRY_ENABLED:0}")
    private int webhookRetryEnabled;

    private boolean enabled() {
        return webhookRetryEnabled == 1;
    }

    /**
     * Executes webhook retry job every 60 seconds
     * with an initial delay of 20 seconds.
     */
    @Scheduled(fixedDelay = 60000, initialDelay = 20000)
    public void retryWebhooks() {
        if (!enabled()) {
            log.debug("[{}] Retry scheduler disabled via config.", ConfigurationConstant.WEBHOOK_ENDPOINT);
            return;
        }
        log.info("[{}] Retry job tick (implement retry queue as needed)", ConfigurationConstant.WEBHOOK_ENDPOINT);
    }
}
