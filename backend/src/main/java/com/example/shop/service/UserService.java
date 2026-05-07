package com.example.shop.service;

import com.example.shop.common.BusinessException;
import com.example.shop.dto.LoginRequest;
import com.example.shop.dto.ProfileRequest;
import com.example.shop.entity.User;
import com.example.shop.mapper.UserMapper;
import com.example.shop.security.AuthContext;
import com.example.shop.security.AuthUser;
import com.example.shop.security.JwtUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class UserService {
  private static final ObjectMapper MAPPER = new ObjectMapper();
  private static final HttpClient HTTP = HttpClient.newHttpClient();

  private final UserMapper userMapper;
  private final JwtUtil jwtUtil;

  @Value("${app.mock-wechat-login:true}")
  private boolean mockWechatLogin;

  @Value("${app.wechat-app-id:}")
  private String wechatAppId;

  @Value("${app.wechat-app-secret:}")
  private String wechatAppSecret;

  public UserService(UserMapper userMapper, JwtUtil jwtUtil) {
    this.userMapper = userMapper;
    this.jwtUtil = jwtUtil;
  }

  public Map<String, Object> login(LoginRequest request) {
    String openId = resolveOpenId(request);
    String nickname = normalize(request.nickname());
    String avatarUrl = normalize(request.avatarUrl());
    String phone = normalize(request.phone());
    User user = userMapper.findByOpenId(openId);
    if (user == null) {
      user = new User();
      user.setOpenId(openId);
      user.setNickname(nickname == null ? "微信用户" : nickname);
      user.setAvatarUrl(avatarUrl);
      user.setPhone(phone);
      user.setRole(0);
      user.setStatus(1);
      userMapper.insert(user);
    } else if (nickname != null || avatarUrl != null || phone != null) {
      userMapper.updateProfile(user.getId(), nickname, avatarUrl, phone);
      user = userMapper.findById(user.getId());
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

  private String resolveOpenId(LoginRequest request) {
    if (mockWechatLogin) {
      return toMockOpenId(request.code());
    }
    if (request.code() == null || request.code().isBlank()) {
      throw new BusinessException(422, "微信登录凭证为空");
    }
    if (isBlank(wechatAppId) || isBlank(wechatAppSecret)) {
      throw new BusinessException(500, "未配置微信登录 appid/secret");
    }
    Map<String, Object> session = fetchWeChatSession(request.code());
    Object errcode = session.get("errcode");
    if (errcode instanceof Number number && number.intValue() != 0) {
      String message = String.valueOf(session.getOrDefault("errmsg", "微信登录失败"));
      throw new BusinessException(502, message);
    }
    Object rawOpenId = session.get("openid");
    String openId = rawOpenId == null ? null : normalize(String.valueOf(rawOpenId));
    if (openId == null) {
      throw new BusinessException(502, "微信登录未返回 openid");
    }
    return openId;
  }

  private Map<String, Object> fetchWeChatSession(String code) {
    String url = "https://api.weixin.qq.com/sns/jscode2session"
        + "?appid=" + encode(wechatAppId)
        + "&secret=" + encode(wechatAppSecret)
        + "&js_code=" + encode(code)
        + "&grant_type=authorization_code";
    try {
      HttpRequest request = HttpRequest.newBuilder(URI.create(url)).GET().build();
      HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
      if (response.statusCode() < 200 || response.statusCode() >= 300) {
        throw new BusinessException(502, "微信登录服务不可用");
      }
      return MAPPER.readValue(response.body(), new TypeReference<>() {});
    } catch (InterruptedException ex) {
      Thread.currentThread().interrupt();
      throw new BusinessException(502, "微信登录请求被中断");
    } catch (BusinessException ex) {
      throw ex;
    } catch (Exception ex) {
      throw new BusinessException(502, "微信登录请求失败");
    }
  }

  private String encode(String value) {
    return URLEncoder.encode(value, StandardCharsets.UTF_8);
  }

  private String normalize(String value) {
    return isBlank(value) ? null : value.trim();
  }

  private boolean isBlank(String value) {
    return value == null || value.isBlank();
  }
}
