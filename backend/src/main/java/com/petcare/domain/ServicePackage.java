package com.petcare.domain;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "service_packages")
public class ServicePackage extends AuditableEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String name;

  @Column(nullable = false)
  private String description;

  @Column(name = "display_price_cent", nullable = false)
  private Integer displayPriceCent;

  @Column(name = "deposit_cent", nullable = false)
  private Integer depositCent;

  @Column(name = "duration_minutes", nullable = false)
  private Integer durationMinutes;

  @Column(name = "sort_order", nullable = false)
  private Integer sortOrder;

  @Column(nullable = false)
  private boolean enabled = true;

  public Long getId() {
    return id;
  }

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
