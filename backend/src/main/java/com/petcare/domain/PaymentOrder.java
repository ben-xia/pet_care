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
@Table(name = "payment_orders")
public class PaymentOrder extends AuditableEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  @JoinColumn(name = "booking_id", nullable = false)
  private Booking booking;

  @Column(name = "out_trade_no", nullable = false, unique = true)
  private String outTradeNo;

  @Column(name = "transaction_id")
  private String transactionId;

  @Column(name = "amount_cent", nullable = false)
  private Integer amountCent;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private PaymentStatus status = PaymentStatus.CREATED;

  @Column(name = "prepay_id")
  private String prepayId;

  @Column(name = "paid_at")
  private LocalDateTime paidAt;

  @Column(name = "callback_at")
  private LocalDateTime callbackAt;

  @Column(name = "raw_notify")
  private String rawNotify;

  public Long getId() {
    return id;
  }

  public Booking getBooking() {
    return booking;
  }

  public void setBooking(Booking booking) {
    this.booking = booking;
  }

  public String getOutTradeNo() {
    return outTradeNo;
  }

  public void setOutTradeNo(String outTradeNo) {
    this.outTradeNo = outTradeNo;
  }

  public String getTransactionId() {
    return transactionId;
  }

  public void setTransactionId(String transactionId) {
    this.transactionId = transactionId;
  }

  public Integer getAmountCent() {
    return amountCent;
  }

  public void setAmountCent(Integer amountCent) {
    this.amountCent = amountCent;
  }

  public PaymentStatus getStatus() {
    return status;
  }

  public void setStatus(PaymentStatus status) {
    this.status = status;
  }

  public String getPrepayId() {
    return prepayId;
  }

  public void setPrepayId(String prepayId) {
    this.prepayId = prepayId;
  }

  public LocalDateTime getPaidAt() {
    return paidAt;
  }

  public void setPaidAt(LocalDateTime paidAt) {
    this.paidAt = paidAt;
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
