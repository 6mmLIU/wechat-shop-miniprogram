package com.example.shop.security;

public record AuthUser(Long userId, String openId, Integer role) {
  public boolean isAdmin() {
    return role != null && role == 1;
  }
}
