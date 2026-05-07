package com.example.shop.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class Category {
  private Long id;
  private String name;
  private Long parentId;
  private Integer sortOrder;
  private String icon;
  private LocalDateTime createdAt;
}
