package com.petcare.security;

public class CurrentUser {
  private final Long id;
  private final String username;
  private final String type;

  public CurrentUser(Long id, String username, String type) {
    this.id = id;
    this.username = username;
    this.type = type;
  }

  public Long getId() {
    return id;
  }

  public String getUsername() {
    return username;
  }

  public String getType() {
    return type;
  }
}
