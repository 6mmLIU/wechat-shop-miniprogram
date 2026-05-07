package com.example.shop.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class Review {
  private Long id;
  private Long userId;
  private Long productId;
  private Long orderItemId;
  private Integer rating;
  private String content;
  private String images;
  private LocalDateTime createdAt;
  private String nickname;
  private String avatarUrl;
}
