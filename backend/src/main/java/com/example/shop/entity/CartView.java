package com.example.shop.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class CartView {
  private Long id;
  private Long userId;
  private Long productId;
  private Long skuId;
  private Integer quantity;
  private Integer checked;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
  private String productName;
  private String productImage;
  private BigDecimal productPrice;
  private Integer productStock;
  private Integer productStatus;
  private String specName;
  private String specValue;
  private BigDecimal skuPrice;
  private Integer skuStock;
}
