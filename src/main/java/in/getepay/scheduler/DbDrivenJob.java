package in.getepay.scheduler;

import com.fasterxml.jackson.databind.ObjectMapper;
import in.getepay.model.JobHistory;
import in.getepay.model.ScheduledJob;
import in.getepay.model.Payment;
import in.getepay.repository.JobHistoryRepository;
import in.getepay.repository.ScheduledJobRepository;
import in.getepay.repository.PaymentRepository;
import in.getepay.service.WebhookService;
import in.getepay.service.RequeryService;
import in.getepay.util.ConfigurationConstant;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Quartz job implementation that dynamically executes scheduled tasks
 * defined in the database (`scheduled_jobs` table).
 * <p>
 * Each job record defines its execution type (WEBHOOK or REQUERY),
 * frequency (via Quartz scheduling), and configuration like payload template,
 * webhook URL, and retry limits.
 * </p>
 *
 * <p>This job is responsible for:
 * <ul>
 *     <li>Loading job metadata from the database</li>
 *     <li>Executing webhook dispatch or payment requery logic</li>
 *     <li>Recording run details and results in the {@code job_history} table</li>
 * </ul>
 * </p>
 *
 * <p>Spring-managed component (annotated with {@code @Component})
 * to enable autowiring of dependent repositories and services.</p>
 *
 * @author
 * @since 1.0
 */
@Component
public class DbDrivenJob implements Job {

    private static final Logger log = LoggerFactory.getLogger(DbDrivenJob.class);

    private final ObjectMapper mapper = new ObjectMapper();

    @Autowired(required = false)
    private ScheduledJobRepository scheduledJobRepository;

    @Autowired(required = false)
    private JobHistoryRepository jobHistoryRepository;

    @Autowired(required = false)
    private WebhookService webhookService;

    @Autowired(required = false)
    private RequeryService requeryService;

    @Autowired(required = false)
    private PaymentRepository paymentRepository;

    /**
     * Public no-argument constructor required by Quartz.
     */
    public DbDrivenJob() {}

    /**
     * Entry point invoked by Quartz for each scheduled execution.
     * Loads job metadata, executes corresponding logic,
     * and records execution details.
     *
     * @param context Quartz job execution context containing job parameters
     * @throws JobExecutionException if an unrecoverable error occurs during execution
     */
    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        Long scheduledJobId = null;
        try {
            Object v = context.getMergedJobDataMap().get("scheduledJobId");
            if (v instanceof Long) scheduledJobId = (Long) v;
            else if (v instanceof Integer) scheduledJobId = ((Integer) v).longValue();
            else if (v != null) scheduledJobId = Long.parseLong(String.valueOf(v));
        } catch (Exception e) {
            log.warn("Could not parse scheduledJobId from JobDataMap: {}", e.getMessage());
        }

        if (scheduledJobId == null) {
            log.error("DbDrivenJob: scheduledJobId is null; aborting execution.");
            return;
        }

        if (scheduledJobRepository == null || jobHistoryRepository == null) {
            log.error("DbDrivenJob: required repositories not injected.");
            return;
        }

        ScheduledJob sj = scheduledJobRepository.findById(scheduledJobId).orElse(null);
        if (sj == null) {
            log.error("DbDrivenJob: scheduled job not found for id={}", scheduledJobId);
            return;
        }

        JobHistory parent = new JobHistory();
        parent.setScheduledJobId(sj.getId());
        parent.setJobName(sj.getJobName());
        parent.setJobType(sj.getJobType());
        parent.setStartedAt(new Date());
        parent.setAttempts(0);
        jobHistoryRepository.save(parent);

        try {
            if ("WEBHOOK".equalsIgnoreCase(sj.getJobType())) {
                handleWebhookJob(sj, parent);
            } else if ("REQUERY".equalsIgnoreCase(sj.getJobType())) {
                handleRequeryJob(sj, parent);
            } else {
                parent.setMessage("Unknown job type: " + sj.getJobType());
                parent.setStatus("FAILED");
                parent.setFinishedAt(new Date());
                jobHistoryRepository.save(parent);
            }
        } catch (Exception e) {
            log.error("DbDrivenJob: Exception executing job id={} name={}: {}", sj.getId(), sj.getJobName(), e.getMessage(), e);
            parent.setMessage("Exception: " + e.getMessage());
            parent.setStatus("FAILED");
            parent.setFinishedAt(new Date());
            jobHistoryRepository.save(parent);
        } finally {
            sj.setLastRun(new Date());
            try {
                scheduledJobRepository.save(sj);
            } catch (Exception ex) {
                log.warn("DbDrivenJob: failed to update scheduled_job.lastRun: {}", ex.getMessage());
            }
        }
    }

    /**
     * Executes a webhook job:
     * <ul>
     *     <li>Fetches candidate payments pending callback</li>
     *     <li>Builds a JSON payload using the configured template</li>
     *     <li>Dispatches webhook calls via {@link WebhookService}</li>
     *     <li>Records per-payment and overall execution history</li>
     * </ul>
     *
     * @param sj     ScheduledJob configuration record
     * @param parent Parent JobHistory entry representing this run
     */
    private void handleWebhookJob(ScheduledJob sj, JobHistory parent) {
        if (sj == null || webhookService == null || paymentRepository == null || jobHistoryRepository == null) {
            parent.setMessage("Missing dependencies");
            parent.setStatus("FAILED");
            parent.setFinishedAt(new Date());
            jobHistoryRepository.save(parent);
            return;
        }

        int batchSize = 10;
        try {
            if (sj.getQueryCriteria() != null && !sj.getQueryCriteria().isEmpty()) {
                Map<String, Object> q = mapper.readValue(sj.getQueryCriteria(), Map.class);
                if (q.containsKey("batchSize"))
                    batchSize = Integer.parseInt(String.valueOf(q.get("batchSize")));
            }
        } catch (Exception e) {
            log.warn("Could not parse queryCriteria for batchSize, using default 10");
        }

        int maxAttempts = sj.getMaxAttempts() == null ? -1 : sj.getMaxAttempts();

        List<Payment> candidates;
        try {
            Integer sinceMinutes = null;
            if (sj.getQueryCriteria() != null && !sj.getQueryCriteria().isEmpty()) {
                Map<String, Object> q = mapper.readValue(sj.getQueryCriteria(), Map.class);
                if (q.containsKey("sinceMinutes")) {
                    sinceMinutes = Integer.parseInt(String.valueOf(q.get("sinceMinutes")));
                }
            }

            if (sinceMinutes != null && sinceMinutes > 0) {
                Date since = new Date(System.currentTimeMillis() - sinceMinutes * 60L * 1000L);
                candidates = paymentRepository.findByCallbackStatusAndUpdatedAtAfter(2, since);
            } else {
                candidates = paymentRepository.findByCallbackStatus(2);
            }
        } catch (Exception e) {
            log.error("DbDrivenJob: error querying payments for webhook job: {}", e.getMessage(), e);
            parent.setMessage("Query error: " + e.getMessage());
            parent.setStatus("FAILED");
            parent.setFinishedAt(new Date());
            jobHistoryRepository.save(parent);
            return;
        }

        if (candidates == null || candidates.isEmpty()) {
            parent.setMessage("No candidate payments found");
            parent.setStatus("SKIPPED");
            parent.setFinishedAt(new Date());
            jobHistoryRepository.save(parent);
            return;
        }

        log.info("DbDrivenJob[id={}] candidates={} (processing in batches of {})", sj.getId(), candidates.size(), batchSize);

        int processed = 0;
        for (int i = 0; i < candidates.size(); i += batchSize) {
            int toIndex = Math.min(i + batchSize, candidates.size());
            List<Payment> batch = candidates.subList(i, toIndex);
            for (Payment p : batch) {
                Date started = new Date();
                try {
                    String payload;
                    if (sj.getPayloadTemplate() != null && sj.getPayloadTemplate().contains("${")) {
                        payload = sj.getPayloadTemplate()
                                .replace("${paymentId}", safe(p.getPaymentId()))
                                .replace("${status}", safe(p.getStatus()))
                                .replace("${amount}", p.getAmount() == null ? "" : p.getAmount().toString())
                                .replace("${mid}", safe(p.getMid()));
                    } else {
                        Map<String, Object> m = new HashMap<>();
                        m.put("paymentId", p.getPaymentId());
                        m.put("status", p.getStatus());
                        m.put("amount", p.getAmount());
                        m.put("mid", p.getMid());
                        payload = mapper.writeValueAsString(m);
                    }

                    String contentType = "application/json";
                    try {
                        if (sj.getQueryCriteria() != null && !sj.getQueryCriteria().isEmpty()) {
                            Map<String, Object> q = mapper.readValue(sj.getQueryCriteria(), Map.class);
                            if (q.containsKey("contentType")) contentType = String.valueOf(q.get("contentType"));
                        }
                    } catch (Exception ignore) {}

                    int attempts = maxAttempts > 0 ? maxAttempts : -1;
                    WebhookService.SendResult r = webhookService.post(sj.getWebhookUrl(), payload, contentType, attempts);

                    JobHistory per = new JobHistory();
                    per.setScheduledJobId(sj.getId());
                    per.setJobName(sj.getJobName());
                    per.setJobType(sj.getJobType());
                    per.setStartedAt(started);
                    per.setFinishedAt(new Date());
                    per.setStatus(r.success ? "SUCCESS" : "FAILED");
                    per.setAttempts(1);
                    per.setMessage(r.message);
                    per.setResponseCode(String.valueOf(r.httpStatus));
                    per.setResponseBody(r.responseBody);
                    jobHistoryRepository.save(per);

                    if (r.success) {
                        try {
                            int updated = paymentRepository.updateCallbackStatusAndSetSentAtIf(p.getPaymentId(), 2, 3);
                            if (updated == 1) {
                                log.info("Marked payment {} callbackstatus 2->3", p.getPaymentId());
                            } else {
                                log.warn("Payment {} not marked 2->3 (maybe changed concurrently)", p.getPaymentId());
                            }
                        } catch (Exception e) {
                            log.warn("Failed to update payment after webhook success for {}: {}", p.getPaymentId(), e.getMessage());
                        }
                    }
                    processed++;
                } catch (Exception ex) {
                    log.error("Error processing payment {}: {}", p.getPaymentId(), ex.getMessage(), ex);
                    JobHistory per = new JobHistory();
                    per.setScheduledJobId(sj.getId());
                    per.setJobName(sj.getJobName());
                    per.setJobType(sj.getJobType());
                    per.setStartedAt(started);
                    per.setFinishedAt(new Date());
                    per.setStatus("FAILED");
                    per.setAttempts(1);
                    per.setMessage("Exception: " + ex.getMessage());
                    jobHistoryRepository.save(per);
                }
            }

            try {
                Thread.sleep(500L);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }

        parent.setMessage("Processed " + processed + " webhooks");
        parent.setStatus("SUCCESS");
        parent.setFinishedAt(new Date());
        jobHistoryRepository.save(parent);
    }

    /**
     * Executes requery jobs which poll external APIs
     * to update transaction statuses for pending payments.
     *
     * @param sj     ScheduledJob configuration record
     * @param parent Parent JobHistory entry
     */
    private void handleRequeryJob(ScheduledJob sj, JobHistory parent) {
        if (requeryService == null || paymentRepository == null) {
            String msg = "Missing requeryService or paymentRepository injection";
            log.error(msg);
            parent.setMessage(msg);
            parent.setStatus("FAILED");
            parent.setFinishedAt(new Date());
            jobHistoryRepository.save(parent);
            return;
        }

        List<Payment> pending;
        try {
            pending = paymentRepository.findByStatus(ConfigurationConstant.RESPONSE_PENDING);
        } catch (Exception ex) {
            log.error("DbDrivenJob: error fetching pending payments: {}", ex.getMessage(), ex);
            parent.setMessage("Error fetching pending payments: " + ex.getMessage());
            parent.setStatus("FAILED");
            parent.setFinishedAt(new Date());
            jobHistoryRepository.save(parent);
            return;
        }

        int requeryed = 0;
        for (Payment p : pending) {
            try {
                requeryService.requeryAndUpdate(p);
                requeryed++;
            } catch (Exception e) {
                log.error("DbDrivenJob: error requerying payment {}: {}", p.getPaymentId(), e.getMessage(), e);
            }
        }

        parent.setMessage("Requeried " + requeryed + " payments");
        parent.setStatus("SUCCESS");
        parent.setFinishedAt(new Date());
        jobHistoryRepository.save(parent);
    }

    /**
     * Utility method to safely convert a value to string.
     *
     * @param o object to convert
     * @return non-null string representation
     */
    private String safe(Object o) {
        return o == null ? "" : String.valueOf(o);
    }
}
