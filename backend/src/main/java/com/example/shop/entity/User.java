package com.example.shop.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class User {
  private Long id;
  private String openId;
  private String nickname;
  private String avatarUrl;
  private String phone;
  private Integer role;
  private Integer status;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}
