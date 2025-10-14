package in.getepay.service;

import in.getepay.model.ResponseCode;
import in.getepay.repository.ResponseCodeRepository;
import in.getepay.util.PaymentStatus;
import org.springframework.stereotype.Service;

/**
 * Service to map raw gateway response codes (SUCCESS/FAILED/PENDING/etc.)
 * into internal numeric payment status values using the response_code table.
 */
@Service
public class ResponseCodeService {

    private final ResponseCodeRepository repo;

    public ResponseCodeService(ResponseCodeRepository repo) {
        this.repo = repo;
    }

    /**
     * Map a raw status string (from gateway) to internal numeric status.
     * @param rawCode Raw status string from gateway API
     * @return internal mapped numeric status (defaults to PENDING if not found)
     */
    public int mapStatus(String rawCode) {
        if (rawCode == null || rawCode.isEmpty()) {
            return PaymentStatus.PENDING.getCode();
        }

        ResponseCode rc = repo.findByCode(rawCode.toUpperCase());
        if (rc != null) {
            return rc.getMappedStatus();
        }

        // Default fallback: treat unknown codes as PENDING
        return PaymentStatus.PENDING.getCode();
    }
}
