package com.example.shop.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

@Data
public class Product {
  private Long id;
  private Long categoryId;
  private String categoryName;
  private String name;
  private BigDecimal price;
  private BigDecimal originalPrice;
  private Integer stock;
  private Integer sales;
  private String mainImage;
  private String description;
  private Integer status;
  private Integer isRecommend;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
  private List<ProductImage> images;
  private List<ProductSku> skus;
  private Boolean favorite;
}
