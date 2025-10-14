package in.getepay.model;

import javax.persistence.*;
import java.util.Date;

/**
 * Entity representing a job configuration for the dynamic scheduler.
 *
 * <p>
 * Each record in this table defines a job that can be scheduled and executed
 * by the system, such as webhook callbacks, re-query tasks, or cleanup jobs.
 * The {@code DbJobScheduler} dynamically loads these jobs at runtime and
 * schedules them based on the provided {@code cronExpression} or
 * {@code intervalSeconds}.
 * </p>
 *
 * <p><b>Table:</b> {@code scheduled_jobs}</p>
 *
 * <p><b>Key Features:</b></p>
 * <ul>
 *   <li>Supports both cron-based and interval-based scheduling.</li>
 *   <li>Allows enabling/disabling jobs dynamically without code changes.</li>
 *   <li>Supports configurable webhook URLs and payload templates.</li>
 *   <li>Tracks retry limits, last run time, and modification timestamps.</li>
 * </ul>
 *
 * <p><b>Example Entry:</b></p>
 * <pre>
 * {@code
 * id: 1
 * job_name: simplibank-webhook-test
 * job_type: WEBHOOK
 * enabled: 1
 * interval_seconds: 30
 * repeat_count: -1
 * payload_template: {"paymentId":"${paymentId}","status":"${status}","amount":"${amount}"}
 * webhook_url: https://internal-simplibank.example.com/internal-webhook
 * max_attempts: 6
 * }
 * </pre>
 *
 * @author
 * @since 1.0
 * @see in.getepay.scheduler.DbJobScheduler
 * @see in.getepay.model.JobHistory
 */
@Entity
@Table(name = "scheduled_jobs")
public class ScheduledJob {

    /** Primary key identifier for the scheduled job. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Human-readable name of the job (e.g., simplibank-webhook-test). */
    private String jobName;

    /** Type of the job (e.g., WEBHOOK, REQUERY, CLEANUP). */
    private String jobType;

    /** Whether this job is enabled (1 = active, 0 = inactive). */
    private Integer enabled = 1;

    /** Optional cron expression for time-based scheduling (e.g., "0 0/5 * * * ?"). */
    private String cronExpression;

    /** Interval in seconds for simple repetitive scheduling when cron is not used. */
    private Integer intervalSeconds;

    /** Number of times to repeat (-1 means infinite). */
    private Integer repeatCount = -1;

    /** JSON template used to construct the webhook or API payload dynamically. */
    @Lob
    private String payloadTemplate;

    /** Target webhook or API endpoint URL for job execution. */
    private String webhookUrl;

    /** Optional query criteria (for dynamic data retrieval before execution). */
    @Lob
    private String queryCriteria;

    /** Maximum number of retry attempts allowed before marking as failed. */
    private Integer maxAttempts = 6;

    /** Timestamp of the last successful or attempted job execution. */
    private Date lastRun;

    /** Record creation timestamp. */
    private Date createdAt = new Date();

    /** Record last update timestamp. */
    private Date updatedAt = new Date();

    // ────────────────────────────────
    // Getters and Setters
    // ────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getJobName() { return jobName; }
    public void setJobName(String jobName) { this.jobName = jobName; }

    public String getJobType() { return jobType; }
    public void setJobType(String jobType) { this.jobType = jobType; }

    public Integer getEnabled() { return enabled; }
    public void setEnabled(Integer enabled) { this.enabled = enabled; }

    public String getCronExpression() { return cronExpression; }
    public void setCronExpression(String cronExpression) { this.cronExpression = cronExpression; }

    public Integer getIntervalSeconds() { return intervalSeconds; }
    public void setIntervalSeconds(Integer intervalSeconds) { this.intervalSeconds = intervalSeconds; }

    public Integer getRepeatCount() { return repeatCount; }
    public void setRepeatCount(Integer repeatCount) { this.repeatCount = repeatCount; }

    public String getPayloadTemplate() { return payloadTemplate; }
    public void setPayloadTemplate(String payloadTemplate) { this.payloadTemplate = payloadTemplate; }

    public String getWebhookUrl() { return webhookUrl; }
    public void setWebhookUrl(String webhookUrl) { this.webhookUrl = webhookUrl; }

    public String getQueryCriteria() { return queryCriteria; }
    public void setQueryCriteria(String queryCriteria) { this.queryCriteria = queryCriteria; }

    public Integer getMaxAttempts() { return maxAttempts; }
    public void setMaxAttempts(Integer maxAttempts) { this.maxAttempts = maxAttempts; }

    public Date getLastRun() { return lastRun; }
    public void setLastRun(Date lastRun) { this.lastRun = lastRun; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }
}
