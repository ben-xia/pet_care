package com.petcare.domain;

import java.time.LocalDate;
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
@Table(name = "bookings")
public class Booking extends AuditableEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  @JoinColumn(name = "mp_user_id", nullable = false)
  private MpUser mpUser;

  @ManyToOne
  @JoinColumn(name = "service_package_id", nullable = false)
  private ServicePackage servicePackage;

  @Column(name = "owner_name", nullable = false)
  private String ownerName;

  @Column(nullable = false)
  private String phone;

  @Column(name = "pet_type", nullable = false)
  private String petType;

  @Column(name = "booking_date", nullable = false)
  private LocalDate bookingDate;

  @Column(name = "time_slot", nullable = false)
  private String timeSlot;

  private String note;

  @Column(name = "internal_remark")
  private String internalRemark;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private BookingStatus status = BookingStatus.PENDING_PAYMENT;

  public Long getId() {
    return id;
  }

  public MpUser getMpUser() {
    return mpUser;
  }

  public void setMpUser(MpUser mpUser) {
    this.mpUser = mpUser;
  }

  public ServicePackage getServicePackage() {
    return servicePackage;
  }

  public void setServicePackage(ServicePackage servicePackage) {
    this.servicePackage = servicePackage;
  }

  public String getOwnerName() {
    return ownerName;
  }

  public void setOwnerName(String ownerName) {
    this.ownerName = ownerName;
  }

  public String getPhone() {
    return phone;
  }

  public void setPhone(String phone) {
    this.phone = phone;
  }

  public String getPetType() {
    return petType;
  }

  public void setPetType(String petType) {
    this.petType = petType;
  }

  public LocalDate getBookingDate() {
    return bookingDate;
  }

  public void setBookingDate(LocalDate bookingDate) {
    this.bookingDate = bookingDate;
  }

  public String getTimeSlot() {
    return timeSlot;
  }

  public void setTimeSlot(String timeSlot) {
    this.timeSlot = timeSlot;
  }

  public String getNote() {
    return note;
  }

  public void setNote(String note) {
    this.note = note;
  }

  public String getInternalRemark() {
    return internalRemark;
  }

  public void setInternalRemark(String internalRemark) {
    this.internalRemark = internalRemark;
  }

  public BookingStatus getStatus() {
    return status;
  }

  public void setStatus(BookingStatus status) {
    this.status = status;
  }
}
