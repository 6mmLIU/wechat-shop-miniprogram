package com.example.shop.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CouponSaveRequest(
    String name,
    Integer type,
    BigDecimal value,
    BigDecimal minAmount,
    Integer totalCount,
    Integer remainCount,
    Integer perLimit,
    LocalDateTime startTime,
    LocalDateTime endTime,
    Integer status
) {
}
