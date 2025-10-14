package in.getepay.repository;

import in.getepay.model.ResponseCode;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository interface for managing {@link ResponseCode} entities.
 *
 * <p>Provides standard CRUD operations and a custom finder method
 * to retrieve a ResponseCode by its raw gateway code.</p>
 *
 * <p>Spring Data JPA will automatically implement this interface at runtime.</p>
 */
public interface ResponseCodeRepository extends JpaRepository<ResponseCode, Long> {

    /**
     * Find a ResponseCode entity by its raw gateway code.
     *
     * @param code the raw response code from the payment gateway (e.g., "SUCCESS", "FAILED")
     * @return the corresponding ResponseCode entity, or null if not found
     */
    ResponseCode findByCode(String code);
}
