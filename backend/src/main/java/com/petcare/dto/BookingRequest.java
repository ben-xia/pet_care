package com.petcare.dto;

import java.time.LocalDate;
import javax.validation.constraints.FutureOrPresent;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class BookingRequest {
  @NotNull(message = "套餐不能为空")
  private Long servicePackageId;

  @NotBlank(message = "主人姓名不能为空")
  private String ownerName;

  @NotBlank(message = "联系电话不能为空")
  private String phone;

  @NotBlank(message = "宠物类型不能为空")
  private String petType;

  @NotNull(message = "预约日期不能为空")
  @FutureOrPresent(message = "预约日期不能早于今天")
  private LocalDate bookingDate;

  @NotBlank(message = "预约时段不能为空")
  private String timeSlot;

  private String note;

  public Long getServicePackageId() {
    return servicePackageId;
  }

  public void setServicePackageId(Long servicePackageId) {
    this.servicePackageId = servicePackageId;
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
}
