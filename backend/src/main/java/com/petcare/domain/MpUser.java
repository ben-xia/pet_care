package com.petcare.domain;

import java.time.LocalDateTime;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "mp_users")
public class MpUser extends AuditableEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true)
  private String openid;

  private String nickname;

  @Column(name = "avatar_url")
  private String avatarUrl;

  @Column(name = "first_login_at", nullable = false)
  private LocalDateTime firstLoginAt;

  @Column(name = "last_login_at", nullable = false)
  private LocalDateTime lastLoginAt;

  public Long getId() {
    return id;
  }

  public String getOpenid() {
    return openid;
  }

  public void setOpenid(String openid) {
    this.openid = openid;
  }

  public String getNickname() {
    return nickname;
  }

  public void setNickname(String nickname) {
    this.nickname = nickname;
  }

  public String getAvatarUrl() {
    return avatarUrl;
  }

  public void setAvatarUrl(String avatarUrl) {
    this.avatarUrl = avatarUrl;
  }

  public LocalDateTime getFirstLoginAt() {
    return firstLoginAt;
  }

  public void setFirstLoginAt(LocalDateTime firstLoginAt) {
    this.firstLoginAt = firstLoginAt;
  }

  public LocalDateTime getLastLoginAt() {
    return lastLoginAt;
  }

  public void setLastLoginAt(LocalDateTime lastLoginAt) {
    this.lastLoginAt = lastLoginAt;
  }
}
