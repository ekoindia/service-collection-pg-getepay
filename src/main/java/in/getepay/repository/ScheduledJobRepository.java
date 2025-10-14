package in.getepay.repository;

import in.getepay.model.ScheduledJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for managing {@link ScheduledJob} entities.
 *
 * <p>
 * This Spring Data JPA repository provides standard CRUD operations
 * and query execution for records in the {@code scheduled_jobs} table.
 * </p>
 *
 * <p><b>Usage Example:</b></p>
 * <pre>
 * {@code
 * @Autowired
 * private ScheduledJobRepository scheduledJobRepository;
 *
 * // Fetch all enabled jobs
 * List<ScheduledJob> activeJobs = scheduledJobRepository.findByEnabled(1);
 *
 * // Save a new job
 * ScheduledJob job = new ScheduledJob();
 * job.setJobName("simplibank-webhook-test");
 * job.setEnabled(1);
 * scheduledJobRepository.save(job);
 * }
 * </pre>
 *
 * <p>
 * The repository supports custom query derivation using Spring Data JPA conventions.
 * For example, the {@link #findByEnabled(Integer)} method retrieves all jobs based
 * on their enabled status.
 * </p>
 *
 * @see ScheduledJob
 * @see org.springframework.data.jpa.repository.JpaRepository
 * @since 1.0
 */
@Repository
public interface ScheduledJobRepository extends JpaRepository<ScheduledJob, Long> {

    /**
     * Retrieves all scheduled jobs filtered by their enabled flag.
     *
     * @param enabled status flag (1 = enabled, 0 = disabled)
     * @return list of {@link ScheduledJob} entities matching the given enabled status
     */
    List<ScheduledJob> findByEnabled(Integer enabled);
}
