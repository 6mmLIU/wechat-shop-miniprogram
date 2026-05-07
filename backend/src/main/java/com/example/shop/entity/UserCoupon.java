package com.example.shop.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class UserCoupon {
  private Long id;
  private Long userId;
  private Long couponId;
  private Integer status;
  private Long orderId;
  private LocalDateTime usedTime;
  private LocalDateTime createdAt;
  private String couponName;
  private Integer couponType;
  private BigDecimal couponValue;
  private BigDecimal minAmount;
  private LocalDateTime endTime;
}
