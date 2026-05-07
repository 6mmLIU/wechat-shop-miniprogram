package com.example.shop.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

@Data
public class OrderEntity {
  private Long id;
  private String orderNo;
  private Long userId;
  private BigDecimal totalAmount;
  private BigDecimal discountAmount;
  private BigDecimal freightAmount;
  private BigDecimal payAmount;
  private Integer status;
  private String receiverName;
  private String receiverPhone;
  private String receiverAddress;
  private Long couponId;
  private Long userCouponId;
  private String trackingNumber;
  private String logisticsCompany;
  private String logisticsTrace;
  private LocalDateTime payTime;
  private LocalDateTime shipTime;
  private LocalDateTime receiveTime;
  private LocalDateTime cancelTime;
  private String remark;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
  private List<OrderItem> items;
}
