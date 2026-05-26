package com.petcare.dto;

import javax.validation.constraints.NotBlank;

public class MpLoginRequest {
  @NotBlank(message = "微信登录 code 不能为空")
  private String code;

  public String getCode() {
    return code;
  }

  public void setCode(String code) {
    this.code = code;
  }
}
