package in.getepay.scheduler;

import in.getepay.model.Payment;
import in.getepay.repository.PaymentRepository;
import in.getepay.service.RefundService;
import in.getepay.util.ConfigurationConstant;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Quartz job that automatically retries failed refunds and processes pending refunds.
 *
 * <p>Enabled via {@code getepay.refund-recon-enabled} in {@code application.yml}.</p>
 */
@Slf4j
@Component
public class RefundJob implements Job {

    private final PaymentRepository paymentRepo;
    private final RefundService refundService;

    @Value("${GETEPAY_REFUND_RECON_ENABLED:0}")
    private int refundReconEnabled;

    public RefundJob(PaymentRepository paymentRepo, RefundService refundService) {
        this.paymentRepo = paymentRepo;
        this.refundService = refundService;
    }

    private boolean enabled() {
        return refundReconEnabled == 1;
    }

    @Override
    public void execute(JobExecutionContext context) {
        if (!enabled()) {
            log.debug("[{}] RefundJob disabled via config.", ConfigurationConstant.REFUND_BASE);
            return;
        }

        log.info("[{}] RefundJob triggered by Quartz", ConfigurationConstant.REFUND_BASE);

        // Prefer processing REFUND_PENDING first
        List<Payment> pendingRefunds = paymentRepo.findByStatus(ConfigurationConstant.STATUS_REFUND_PENDING);
        List<Payment> failedPayments = paymentRepo.findByStatus(ConfigurationConstant.REFUND_FAILED);

        if ((pendingRefunds == null || pendingRefunds.isEmpty()) &&
                (failedPayments == null || failedPayments.isEmpty())) {
            log.info("[{}] No payments pending refund.", ConfigurationConstant.REFUND_BASE);
            return;
        }

        // process pending refunds
        if (pendingRefunds != null) {
            for (Payment p : pendingRefunds) {
                try {
                    log.info("[{}] Processing pending refund paymentId={} getepayTxnId={}",
                            ConfigurationConstant.REFUND_BASE, p.getPaymentId(), p.getGetepayTxnId());
                    refundService.requestRefundByIds(
                            p.getPaymentId(),
                            p.getGetepayTxnId(),
                            p.getAmount(),
                            "Scheduler refund"
                    );
                } catch (Exception e) {
                    log.error("[{}] Error processing pending refund for paymentId={}: {}",
                            ConfigurationConstant.REFUND_BASE, p.getPaymentId(), e.getMessage(), e);
                }
            }
        }

        // process previously failed refunds (retry)
        if (failedPayments != null) {
            for (Payment p : failedPayments) {
                try {
                    log.info("[{}] Retrying failed refund paymentId={} getepayTxnId={}",
                            ConfigurationConstant.REFUND_BASE, p.getPaymentId(), p.getGetepayTxnId());
                    refundService.requestRefundByIds(
                            p.getPaymentId(),
                            p.getGetepayTxnId(),
                            p.getAmount(),
                            "Scheduler retry refund"
                    );
                } catch (Exception e) {
                    log.error("[{}] Error retrying failed refund for paymentId={}: {}",
                            ConfigurationConstant.REFUND_BASE, p.getPaymentId(), e.getMessage(), e);
                }
            }
        }
    }
}
