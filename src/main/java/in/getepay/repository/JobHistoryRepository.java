package in.getepay.repository;

import in.getepay.model.JobHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for {@link JobHistory} records.
 *
 * <p>
 * This Spring Data JPA repository provides CRUD operations and common
 * JPA query capabilities for the {@code job_history} table through the
 * {@link JobHistory} entity.
 * </p>
 *
 * <p><b>Typical usage</b>:
 * <pre>
 * {@code
 * @Autowired
 * private JobHistoryRepository jobHistoryRepository;
 *
 * JobHistory h = new JobHistory();
 * h.setJobName("example");
 * jobHistoryRepository.save(h);
 *
 * List<JobHistory> all = jobHistoryRepository.findAll();
 * }
 * </pre>
 * </p>
 *
 * <p>
 * Repository methods are by default transactional for simple CRUD operations
 * (transaction semantics are provided by Spring Data / Spring Transaction AOP).
 * For more complex or bulk operations, prefer adding service layer methods
 * annotated with {@code @Transactional} and using this repository inside them.
 * </p>
 *
 * <p>
 * Add custom query methods here if you need to look up job history records
 * by job id, scheduled job id, status, date range, etc.
 * </p>
 *
 * @see JobHistory
 * @since 1.0
 */
@Repository
public interface JobHistoryRepository extends JpaRepository<JobHistory, Long> { }
