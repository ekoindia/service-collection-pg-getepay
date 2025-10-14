package in.getepay.scheduler;

import in.getepay.model.Payment;
import in.getepay.repository.PaymentRepository;
import in.getepay.util.ConfigurationConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Scheduler for retrying pending payments.
 *
 * <p>Reads the <code>getepay.payment-retry-enabled</code> flag from
 * <code>application.yml</code>. If enabled, it periodically fetches
 * pending payments and triggers retry logic.</p>
 */
@Slf4j
@Component
public class PaymentRetryScheduler {

    private final PaymentRepository paymentRepo;

    @Value("${GETEPAY_PAYMENT_RETRY_ENABLED:0")
    private int paymentRetryEnabled;

    public PaymentRetryScheduler(PaymentRepository paymentRepo) {
        this.paymentRepo = paymentRepo;
    }

    private boolean enabled() {
        return paymentRetryEnabled == 1;
    }

    /**
     * Executes payment retry job every 60 seconds
     * with an initial delay of 10 seconds.
     */
    @Scheduled(fixedDelay = 60000, initialDelay = 10000)
    public void retryPendingPayments() {
        if (!enabled()) {
            log.debug("[{}] Retry scheduler disabled via config.", ConfigurationConstant.PAY_BASE);
            return;
        }
        log.info("[{}] Retry job started", ConfigurationConstant.PAY_BASE);

        List<Payment> pend = paymentRepo.findByStatus(ConfigurationConstant.RESPONSE_PENDING);
        log.info("[{}] Retry job finished ({} pending)", ConfigurationConstant.PAY_BASE, pend.size());

        // TODO: implement actual retry logic (e.g., re-post to gateway, trigger callback, etc.)
    }
}
