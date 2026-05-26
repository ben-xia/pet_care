package com.petcare.dto;

import java.util.ArrayList;
import java.util.List;
import javax.validation.constraints.NotBlank;

public class RoleRequest {
  @NotBlank(message = "角色编码不能为空")
  private String code;

  @NotBlank(message = "角色名称不能为空")
  private String name;

  private List<Long> permissionIds = new ArrayList<Long>();

  public String getCode() {
    return code;
  }

  public void setCode(String code) {
    this.code = code;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public List<Long> getPermissionIds() {
    return permissionIds;
  }

  public void setPermissionIds(List<Long> permissionIds) {
    this.permissionIds = permissionIds;
  }
}
