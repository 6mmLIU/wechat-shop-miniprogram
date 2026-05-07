package com.example.shop.entity;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class OrderItem {
  private Long id;
  private Long orderId;
  private Long productId;
  private Long skuId;
  private String productName;
  private String productImage;
  private String specName;
  private String specValue;
  private BigDecimal productPrice;
  private Integer quantity;
  private BigDecimal subtotal;
  private Integer isReviewed;
}
