package com.example.shop.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class Address {
  private Long id;
  private Long userId;
  private String receiverName;
  private String receiverPhone;
  private String province;
  private String city;
  private String district;
  private String detailAddress;
  private Integer isDefault;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;

  public String fullAddress() {
    return String.join("", nullToEmpty(province), nullToEmpty(city), nullToEmpty(district), nullToEmpty(detailAddress));
  }

  private String nullToEmpty(String value) {
    return value == null ? "" : value;
  }
}
