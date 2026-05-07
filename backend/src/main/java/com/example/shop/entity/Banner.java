package com.example.shop.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class Banner {
  private Long id;
  private String title;
  private String imageUrl;
  private String linkType;
  private Long linkId;
  private Integer sortOrder;
  private Integer status;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}
