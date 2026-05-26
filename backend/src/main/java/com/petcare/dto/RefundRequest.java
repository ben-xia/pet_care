package com.petcare.dto;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class RefundRequest {
  @NotNull(message = "退款金额不能为空")
  @Min(value = 1, message = "退款金额必须大于 0")
  private Integer amountCent;

  @NotBlank(message = "退款原因不能为空")
  private String reason;

  public Integer getAmountCent() {
    return amountCent;
  }

  public void setAmountCent(Integer amountCent) {
    this.amountCent = amountCent;
  }

  public String getReason() {
    return reason;
  }

  public void setReason(String reason) {
    this.reason = reason;
  }
}
