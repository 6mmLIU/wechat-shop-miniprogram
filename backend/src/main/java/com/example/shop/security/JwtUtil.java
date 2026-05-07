package com.example.shop.security;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtUtil {
  private static final ObjectMapper MAPPER = new ObjectMapper();

  @Value("${app.jwt-secret}")
  private String secret;

  @Value("${app.jwt-ttl-hours}")
  private long ttlHours;

  private byte[] secretBytes;

  @PostConstruct
  void init() {
    secretBytes = secret.getBytes(StandardCharsets.UTF_8);
  }

  public String create(AuthUser user) {
    Map<String, Object> header = Map.of("alg", "HS256", "typ", "JWT");
    Map<String, Object> payload = new LinkedHashMap<>();
    payload.put("uid", user.userId());
    payload.put("openid", user.openId());
    payload.put("role", user.role());
    payload.put("exp", Instant.now().plusSeconds(ttlHours * 3600).getEpochSecond());

    String head = base64Json(header);
    String body = base64Json(payload);
    return head + "." + body + "." + sign(head + "." + body);
  }

  public AuthUser parse(String token) {
    try {
      String[] parts = token.split("\\.");
      if (parts.length != 3 || !sign(parts[0] + "." + parts[1]).equals(parts[2])) {
        return null;
      }
      Map<String, Object> payload = MAPPER.readValue(Base64.getUrlDecoder().decode(parts[1]), new TypeReference<>() {});
      Number exp = (Number) payload.get("exp");
      if (exp == null || exp.longValue() < Instant.now().getEpochSecond()) {
        return null;
      }
      Number uid = (Number) payload.get("uid");
      Number role = (Number) payload.get("role");
      return new AuthUser(uid.longValue(), (String) payload.get("openid"), role.intValue());
    } catch (Exception ignored) {
      return null;
    }
  }

  private String base64Json(Object value) {
    try {
      return Base64.getUrlEncoder().withoutPadding().encodeToString(MAPPER.writeValueAsBytes(value));
    } catch (Exception ex) {
      throw new IllegalStateException(ex);
    }
  }

  private String sign(String value) {
    try {
      Mac mac = Mac.getInstance("HmacSHA256");
      mac.init(new SecretKeySpec(secretBytes, "HmacSHA256"));
      return Base64.getUrlEncoder().withoutPadding().encodeToString(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
    } catch (Exception ex) {
      throw new IllegalStateException(ex);
    }
  }
}
