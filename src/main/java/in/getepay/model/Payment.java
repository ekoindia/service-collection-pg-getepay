package in.getepay.model;

import javax.persistence.*;
import java.util.Date;

/**
 * Entity class representing a payment transaction.
 *
 * <p>This maps to the {@code payments} table in the database and stores
 * all details related to a payment transaction such as merchant ID,
 * status, response codes, beneficiary details, and refund tracking.</p>
 */
@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "payment_id", unique = true)
    private String paymentId;           // ekotrxnid

    @Column(name = "mid")
    private String mid;

    @Column(name = "amount")
    private Double amount;

    @Column(name = "status")
    private String status;              // INITIATED / SUCCESS / FAILED

    @Column(name = "response_code")
    private String responseCode;        // PG response code like SUCCESS, FAILED, ERR01

    @Column(name = "created_at")
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt;

    @Column(name = "updated_at")
    @Temporal(TemporalType.TIMESTAMP)
    private Date updatedAt;

    @Column(name = "mobile_number")
    private String initiatorId;

    @Column(name = "payer_name")
    private String payerName;

    @Column(name = "vpa")
    private String vpa;

    @Column(name = "beneficiary_name")
    private String beneficiaryName;

    @Column(name = "remark")
    private String remark;

    @Column(name = "getepay_txn_id")
    private String getepayTxnId;       // PG "paymentId"

    @Column(name = "refund_tid")
    private String refundTid;          // refund tracking id

    @Column(name = "callbackstatus")
    private Integer callbackStatus;     // default 2

    // --- Getters & Setters ---

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }

    public String getMid() { return mid; }
    public void setMid(String mid) { this.mid = mid; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getResponseCode() { return responseCode; }
    public void setResponseCode(String responseCode) { this.responseCode = responseCode; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }

    public String getInitiatorId() { return initiatorId; }
    public void setInitiatorId(String initiatorId) { this.initiatorId = initiatorId; }

    public String getPayerName() { return payerName; }
    public void setPayerName(String payerName) { this.payerName = payerName; }

    public String getVpa() { return vpa; }
    public void setVpa(String vpa) { this.vpa = vpa; }

    public String getBeneficiaryName() { return beneficiaryName; }
    public void setBeneficiaryName(String beneficiaryName) { this.beneficiaryName = beneficiaryName; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }

    public String getGetepayTxnId() { return getepayTxnId; }
    public void setGetepayTxnId(String getepayTxnId) { this.getepayTxnId = getepayTxnId; }

    public String getRefundTid() { return refundTid; }
    public void setRefundTid(String refundTid) { this.refundTid = refundTid; }

    public Integer getCallbackStatus() { return callbackStatus; }
    public void setCallbackStatus(Integer callbackStatus) { this.callbackStatus = callbackStatus; }
}
