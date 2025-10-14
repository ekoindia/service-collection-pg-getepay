package in.getepay.repository;

import in.getepay.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByPaymentId(String paymentId);

    Optional<Payment> findByGetepayTxnId(String getepayTxnId);

    List<Payment> findByStatus(String status);

    List<Payment> findByUpdatedAtAfter(Date after);

    // IMPORTANT: callbackstatus column is VARCHAR -> use String param
    List<Payment> findByCallbackStatus(Integer callbackStatus);

    List<Payment> findByCallbackStatusAndUpdatedAtAfter(Integer callbackStatus, Date after);

    /**
     * Atomic update (native SQL) to change callbackstatus from :from -> :to.
     * Both from/to are strings because DB column is varchar.
     */
    @Modifying
    @Transactional
    @Query(value = "UPDATE payments SET callbackstatus = :to, updated_at = NOW() WHERE payment_id = :paymentId AND callbackstatus = :from", nativeQuery = true)
    int updateCallbackStatusIf(@Param("paymentId") String paymentId,
                               @Param("from") String from,
                               @Param("to") String to);

    /**
     * Atomically change callbackstatus and set webhook_sent_at (native SQL).
     * Uses string params for from/to.
     */
    @Modifying
    @Transactional
    @Query(value = "UPDATE payments SET callbackstatus = :to, webhook_sent_at = NOW(), updated_at = NOW() WHERE payment_id = :paymentId AND callbackstatus = :from", nativeQuery = true)
    int updateCallbackStatusAndSetSentAtIf(@Param("paymentId") String paymentId,
                                           @Param("from") Integer from,
                                           @Param("to") Integer to);

}
