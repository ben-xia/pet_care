package com.petcare.dto;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class ServicePackageRequest {
  @NotBlank(message = "套餐名称不能为空")
  private String name;

  @NotBlank(message = "套餐说明不能为空")
  private String description;

  @NotNull(message = "展示价格不能为空")
  @Min(value = 1, message = "展示价格必须大于 0")
  private Integer displayPriceCent;

  @NotNull(message = "定金金额不能为空")
  @Min(value = 1, message = "定金金额必须大于 0")
  private Integer depositCent;

  @NotNull(message = "服务时长不能为空")
  @Min(value = 1, message = "服务时长必须大于 0")
  private Integer durationMinutes;

  @NotNull(message = "排序不能为空")
  private Integer sortOrder;

  private boolean enabled = true;

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public Integer getDisplayPriceCent() {
    return displayPriceCent;
  }

  public void setDisplayPriceCent(Integer displayPriceCent) {
    this.displayPriceCent = displayPriceCent;
  }

  public Integer getDepositCent() {
    return depositCent;
  }

  public void setDepositCent(Integer depositCent) {
    this.depositCent = depositCent;
  }

  public Integer getDurationMinutes() {
    return durationMinutes;
  }

  public void setDurationMinutes(Integer durationMinutes) {
    this.durationMinutes = durationMinutes;
  }

  public Integer getSortOrder() {
    return sortOrder;
  }

  public void setSortOrder(Integer sortOrder) {
    this.sortOrder = sortOrder;
  }

  public boolean isEnabled() {
    return enabled;
  }

  public void setEnabled(boolean enabled) {
    this.enabled = enabled;
  }
}
