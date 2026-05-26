package com.petcare.dto;

import java.util.List;

public class TokenResponse {
  private String token;
  private String username;
  private List<String> permissions;

  public TokenResponse(String token, String username, List<String> permissions) {
    this.token = token;
    this.username = username;
    this.permissions = permissions;
  }

  public String getToken() {
    return token;
  }

  public String getUsername() {
    return username;
  }

  public List<String> getPermissions() {
    return permissions;
  }
}
