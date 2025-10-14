package in.getepay.model;

import javax.persistence.*;
import java.util.Date;

/**
 * Entity representing the execution history of a scheduled job.
 *
 * <p>
 * Each record in this table corresponds to one execution attempt of a job
 * configured in the {@code scheduled_jobs} table. The history includes timing,
 * status, response, and retry metadata to help monitor and debug job execution.
 * </p>
 *
 * <p><b>Table:</b> {@code job_history}</p>
 *
 * <p><b>Usage Example:</b></p>
 * <pre>
 * {@code
 * JobHistory history = new JobHistory();
 * history.setScheduledJobId(1L);
 * history.setJobName("simplibank-webhook-test");
 * history.setJobType("WEBHOOK");
 * history.setStartedAt(new Date());
 * history.setStatus("SUCCESS");
 * jobHistoryRepository.save(history);
 * }
 * </pre>
 *
 * @author
 * @since 1.0
 * @see in.getepay.repository.JobHistoryRepository
 * @see in.getepay.model.ScheduledJob
 */
@Entity
@Table(name = "job_history")
public class JobHistory {

    /** Primary key identifier for the job history record. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Foreign key reference to the associated scheduled job. */
    private Long scheduledJobId;

    /** Human-readable name of the job that executed. */
    private String jobName;

    /** Type of the job (e.g., WEBHOOK, REQUERY, CLEANUP). */
    private String jobType;

    /** Timestamp marking when the job execution started. */
    private Date startedAt;

    /** Timestamp marking when the job execution finished. */
    private Date finishedAt;

    /** Execution status (e.g., SUCCESS, FAILED, RETRY_PENDING). */
    private String status;

    /** Number of execution attempts for this job instance. */
    private Integer attempts;

    /** Additional message or error details logged during execution. */
    @Lob
    private String message;

    /** Response code returned by the external system, if applicable. */
    private String responseCode;

    /** Raw response body or payload from the external API, if applicable. */
    @Lob
    private String responseBody;

    /** Timestamp marking when this record was created. */
    private Date createdAt = new Date();

    // ────────────────────────────────
    // Getters and Setters
    // ────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getScheduledJobId() { return scheduledJobId; }
    public void setScheduledJobId(Long scheduledJobId) { this.scheduledJobId = scheduledJobId; }

    public String getJobName() { return jobName; }
    public void setJobName(String jobName) { this.jobName = jobName; }

    public String getJobType() { return jobType; }
    public void setJobType(String jobType) { this.jobType = jobType; }

    public Date getStartedAt() { return startedAt; }
    public void setStartedAt(Date startedAt) { this.startedAt = startedAt; }

    public Date getFinishedAt() { return finishedAt; }
    public void setFinishedAt(Date finishedAt) { this.finishedAt = finishedAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getAttempts() { return attempts; }
    public void setAttempts(Integer attempts) { this.attempts = attempts; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getResponseCode() { return responseCode; }
    public void setResponseCode(String responseCode) { this.responseCode = responseCode; }

    public String getResponseBody() { return responseBody; }
    public void setResponseBody(String responseBody) { this.responseBody = responseBody; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}
