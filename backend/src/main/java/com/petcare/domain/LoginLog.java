package com.petcare.domain;

import java.time.LocalDateTime;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.PrePersist;
import javax.persistence.Table;

@Entity
@Table(name = "login_logs")
public class LoginLog {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String username;

  private String ip;

  @Column(name = "user_agent")
  private String userAgent;

  @Column(nullable = false)
  private boolean success;

  private String message;

  @Column(name = "created_at", nullable = false)
  private LocalDateTime createdAt;

  @PrePersist
  public void prePersist() {
    this.createdAt = LocalDateTime.now();
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public void setIp(String ip) {
    this.ip = ip;
  }

  public void setUserAgent(String userAgent) {
    this.userAgent = userAgent;
  }

  public void setSuccess(boolean success) {
    this.success = success;
  }

  public void setMessage(String message) {
    this.message = message;
  }
}
