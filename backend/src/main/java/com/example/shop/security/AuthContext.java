package com.example.shop.security;

import com.example.shop.common.BusinessException;

public final class AuthContext {
  private static final ThreadLocal<AuthUser> HOLDER = new ThreadLocal<>();

  private AuthContext() {
  }

  public static void set(AuthUser user) {
    HOLDER.set(user);
  }

  public static AuthUser get() {
    AuthUser user = HOLDER.get();
    if (user == null) {
      throw new BusinessException(401, "请先登录");
    }
    return user;
  }

  public static Long userId() {
    return get().userId();
  }

  public static void requireAdmin() {
    if (!get().isAdmin()) {
      throw new BusinessException(403, "需要管理员权限");
    }
  }

  public static void clear() {
    HOLDER.remove();
  }
}
