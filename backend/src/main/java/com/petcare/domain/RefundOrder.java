package com.petcare.domain;

import java.time.LocalDateTime;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

@Entity
@Table(name = "refund_orders")
public class RefundOrder extends AuditableEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  @JoinColumn(name = "payment_order_id", nullable = false)
  private PaymentOrder paymentOrder;

  @Column(name = "out_refund_no", nullable = false, unique = true)
  private String outRefundNo;

  @Column(name = "refund_id")
  private String refundId;

  @Column(name = "refund_amount_cent", nullable = false)
  private Integer refundAmountCent;

  @Column(nullable = false)
  private String reason;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private RefundStatus status = RefundStatus.CREATED;

  @Column(name = "callback_at")
  private LocalDateTime callbackAt;

  @Column(name = "raw_notify")
  private String rawNotify;

  public Long getId() {
    return id;
  }

  public PaymentOrder getPaymentOrder() {
    return paymentOrder;
  }

  public void setPaymentOrder(PaymentOrder paymentOrder) {
    this.paymentOrder = paymentOrder;
  }

  public String getOutRefundNo() {
    return outRefundNo;
  }

  public void setOutRefundNo(String outRefundNo) {
    this.outRefundNo = outRefundNo;
  }

  public String getRefundId() {
    return refundId;
  }

  public void setRefundId(String refundId) {
    this.refundId = refundId;
  }

  public Integer getRefundAmountCent() {
    return refundAmountCent;
  }

  public void setRefundAmountCent(Integer refundAmountCent) {
    this.refundAmountCent = refundAmountCent;
  }

  public String getReason() {
    return reason;
  }

  public void setReason(String reason) {
    this.reason = reason;
  }

  public RefundStatus getStatus() {
    return status;
  }

  public void setStatus(RefundStatus status) {
    this.status = status;
  }

  public LocalDateTime getCallbackAt() {
    return callbackAt;
  }

  public void setCallbackAt(LocalDateTime callbackAt) {
    this.callbackAt = callbackAt;
  }

  public String getRawNotify() {
    return rawNotify;
  }

  public void setRawNotify(String rawNotify) {
    this.rawNotify = rawNotify;
  }
}
