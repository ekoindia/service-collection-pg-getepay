package in.getepay.repository;

import in.getepay.model.ApiLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for managing {@link ApiLog} entities.
 *
 * <p>This interface extends {@link JpaRepository} to provide standard
 * CRUD operations, pagination, and sorting capabilities for API log records.</p>
 *
 * <p>Spring will automatically implement this interface at runtime.</p>
 */
@Repository
public interface ApiLogRepository extends JpaRepository<ApiLog, Long> { }
