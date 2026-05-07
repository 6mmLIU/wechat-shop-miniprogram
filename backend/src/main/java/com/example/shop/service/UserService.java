package com.example.shop.service;

import com.example.shop.common.BusinessException;
import com.example.shop.dto.LoginRequest;
import com.example.shop.dto.ProfileRequest;
import com.example.shop.entity.User;
import com.example.shop.mapper.UserMapper;
import com.example.shop.security.AuthContext;
import com.example.shop.security.AuthUser;
import com.example.shop.security.JwtUtil;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class UserService {
  private final UserMapper userMapper;
  private final JwtUtil jwtUtil;

  public UserService(UserMapper userMapper, JwtUtil jwtUtil) {
    this.userMapper = userMapper;
    this.jwtUtil = jwtUtil;
  }

  public Map<String, Object> login(LoginRequest request) {
    String openId = toMockOpenId(request.code());
    User user = userMapper.findByOpenId(openId);
    if (user == null) {
      user = new User();
      user.setOpenId(openId);
      user.setNickname(request.nickname() == null || request.nickname().isBlank() ? "微信用户" : request.nickname());
      user.setAvatarUrl(request.avatarUrl());
      user.setPhone(request.phone());
      user.setRole(0);
      user.setStatus(1);
      userMapper.insert(user);
    }
    if (user.getStatus() != null && user.getStatus() == 0) {
      throw new BusinessException(403, "账号已被禁用");
    }
    String token = jwtUtil.create(new AuthUser(user.getId(), user.getOpenId(), user.getRole()));
    return Map.of("token", token, "user", user);
  }

  public User profile() {
    return userMapper.findById(AuthContext.userId());
  }

  public User update(ProfileRequest request) {
    userMapper.updateProfile(AuthContext.userId(), request.nickname(), request.avatarUrl(), request.phone());
    return profile();
  }

  private String toMockOpenId(String code) {
    if (code == null || code.isBlank()) {
      return "mock_" + UUID.randomUUID();
    }
    return code.startsWith("mock_") ? code : "mock_" + code;
  }
}
