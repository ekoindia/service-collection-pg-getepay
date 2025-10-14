package in.getepay.model;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;

/**
 * Entity representing a payment gateway response code mapping.
 *
 * <p>This maps to the {@code response_code} table in the database and
 * stores the raw gateway response code, its description, and the
 * internal numeric mapping used in the system.</p>
 */
@Getter
@Setter
@Entity
@Table(name = "response_code")
public class ResponseCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String code;  // Raw gateway code like "SUCCESS", "FAILED"

    private String description;

    @Column(name = "mapped_status", nullable = false)
    private Integer mappedStatus; // Our internal numeric mapping

    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt = new Date();

}
