package com.example.shop.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class Coupon {
  private Long id;
  private String name;
  private Integer type;
  private BigDecimal value;
  private BigDecimal minAmount;
  private Integer totalCount;
  private Integer remainCount;
  private Integer perLimit;
  private LocalDateTime startTime;
  private LocalDateTime endTime;
  private Integer status;
  private LocalDateTime createdAt;
}
