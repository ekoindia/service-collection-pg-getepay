package in.getepay.model;

import javax.persistence.*;
import java.util.Date;

/**
 * Entity representing API request/response logs.
 *
 * Simplified to only keep request/response payloads,
 * response status, and payment reference.
 */
@Entity
@Table(name = "api_log")
public class ApiLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Associated Payment ID for traceability */
    @Column(name = "payment_id")
    private String paymentId;

    /** Raw request payload (stringified JSON or Map) */
    @Lob
    @Column(name = "request")
    private String request;

    /** Raw response payload (stringified JSON) */
    @Lob
    @Column(name = "response")
    private String response;

    /** HTTP status code from external call */
    @Column(name = "response_status")
    private Integer responseStatus;

    /** Created timestamp */
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "created_at")
    private Date createdAt;

    /** Updated timestamp */
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "updated_at")
    private Date updatedAt;

    public ApiLog() {}

    public ApiLog(String request) {
        this.request = request;
        this.createdAt = new Date();
    }

    // --- Getters & Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }

    public String getRequest() { return request; }
    public void setRequest(String request) { this.request = request; }

    public String getResponse() { return response; }
    public void setResponse(String response) { this.response = response; }

    public Integer getResponseStatus() { return responseStatus; }
    public void setResponseStatus(Integer responseStatus) { this.responseStatus = responseStatus; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }
}
