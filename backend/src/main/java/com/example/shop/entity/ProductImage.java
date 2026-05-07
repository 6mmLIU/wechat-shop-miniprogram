package com.example.shop.entity;

import lombok.Data;

@Data
public class ProductImage {
  private Long id;
  private Long productId;
  private String imageUrl;
  private Integer sortOrder;
}
