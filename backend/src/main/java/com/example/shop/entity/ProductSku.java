package com.example.shop.entity;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class ProductSku {
  private Long id;
  private Long productId;
  private String specName;
  private String specValue;
  private BigDecimal price;
  private Integer stock;
  private String imageUrl;
}
